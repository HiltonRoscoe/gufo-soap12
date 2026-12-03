package com.hiltonroscoe.gufo.soap12;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Camille text is the source. Each development is translated, checked
 * against its coverage rows, and walked on the concrete machine.
 * Sentences the checker rejects stay in the registry with that rejection.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String RELAY_REJECTION =
            "not Event-B text at '∪' in kept ≔ (relayable ∩ ignored) ∪ reinserted";
    private static final String UNIVERSAL_REJECTION =
            "not Event-B text at '∀' in ∀b·(b∈mandatory⇒understood(b)=TRUE)";
    private static final String NAMESPACE_REJECTION =
            "not Event-B text at '∀' in ∀n·(n∈before⇒n∈after)";
    private static final String ROUND_TRIP_REJECTION =
            "SoapEncodingWrite does not type constant decoded";

    private static final Map<String, Path> PROJECTS = new LinkedHashMap<>();

    @BeforeAll
    static void translateCamille() throws Exception {
        for (String development : List.of(
                "must-understand",
                "version-mismatch",
                "sender-malformed",
                "body-processing",
                "relay-forward",
                "encoding-write")) {
            PROJECTS.put(development, CamilleProject.generate(ROOT.resolve("eventb").resolve(development)));
        }
    }

    @Test
    void reasonedModulesDoNotImportTheEventBVocabulary() throws Exception {
        List<Path> files = new ArrayList<>();
        try (var ontology = Files.list(ROOT.resolve("ontology"))) {
            ontology.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        try (var questions = Files.list(ROOT.resolve("cq"))) {
            questions.filter(path -> path.toString().endsWith(".ttl")).forEach(files::add);
        }
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file + " names the Event-B coverage vocabulary");
            assertFalse(text.contains("eventb/"), file + " points at the Event-B directory");
        }
    }

    @Test
    void processingTransitionsReachTheAfterStateTheSentenceNames() throws Exception {
        String registry = registry();
        assertDoesNotImportAReasonedModule(registry);
        record Law(String directory, String prefix, String id, String machine, String event,
                   String flag, String after, String guard) {
        }
        List<Law> laws = List.of(
                new Law("must-understand", "soap:EventB-mu-", "soap:EventB-mu-stop",
                        "MustUnderstandStop_flag.bum", "stop", "stoppedFlag", "ununderstood", "code=MustUnderstandCode"),
                new Law("version-mismatch", "soap:EventB-ver-", "soap:EventB-ver-reject",
                        "VersionMismatchStop_flag.bum", "reject", "faultedFlag", "versionFaulted", "code=VersionMismatch"),
                new Law("sender-malformed", "soap:EventB-snd-", "soap:EventB-snd-reject",
                        "SenderMalformedStop_flag.bum", "reject", "faultedFlag", "senderFaulted", "code=SenderCode"),
                new Law("body-processing", "soap:EventB-body-", "soap:EventB-body-process",
                        "BodyProcessing_flag.bum", "process", "processedFlag", "bodyProcessed", "failed=FALSE"),
                new Law("relay-forward", "soap:EventB-fwd-", "soap:EventB-fwd-forward",
                        "RelayForward_flag.bum", "forward", "forwardedFlag", "forwarded", "required=TRUE"),
                new Law("encoding-write", "soap:EventB-enc-", "soap:EventB-enc-encode",
                        "EncodingWrite_flag.bum", "encode", "writtenFlag", "written", "element∈Element"));
        for (Law law : laws) {
            Set<String> ids = EventBText.check(PROJECTS.get(law.directory), registry, law.prefix);
            assertTrue(ids.contains(law.id), law.id);
            assertTrue(ids.contains(law.id + "-flag"), law.id);
            List<String> variables = List.of("phase", law.flag);
            Set<String> seen = walk(
                    PROJECTS.get(law.directory).resolve(law.machine),
                    variables,
                    state -> law.after.equals(state.get("phase")) == "TRUE".equals(state.get(law.flag)));
            assertEquals(Set.of("pending,FALSE", law.after + ",TRUE"), seen, law.directory);
            Map<String, EventSpec> specs = events(PROJECTS.get(law.directory).resolve(law.machine));
            assertTrue(specs.get(law.event).guards.contains(law.guard), law.guard);
            assertEquals(law.event, specs.get(law.event).refines, law.directory);
        }
        Map<String, EventSpec> mustUnderstand = events(
                PROJECTS.get("must-understand").resolve("MustUnderstandStop_flag.bum"));
        assertTrue(mustUnderstand.get("stop").guards.contains("understood=FALSE"));
        assertTrue(mustUnderstand.get("stop").guards.contains("onHeader=TRUE"));
        assertTrue(mustUnderstand.get("stop").guards.contains("mandatory=TRUE"));
        Map<String, EventSpec> version = events(
                PROJECTS.get("version-mismatch").resolve("VersionMismatchStop_flag.bum"));
        assertTrue(version.get("reject").guards.contains("supported=FALSE"));
        Map<String, EventSpec> sender = events(
                PROJECTS.get("sender-malformed").resolve("SenderMalformedStop_flag.bum"));
        assertTrue(sender.get("reject").guards.contains("supported=TRUE"));
        assertTrue(sender.get("reject").guards.contains("wellFormed=FALSE"));
        Map<String, EventSpec> body = events(
                PROJECTS.get("body-processing").resolve("BodyProcessing_flag.bum"));
        assertTrue(body.get("process").guards.contains("receiver∈Receiver"));
        Map<String, EventSpec> relay = events(
                PROJECTS.get("relay-forward").resolve("RelayForward_flag.bum"));
        assertTrue(relay.get("forward").guards.contains("faulted=FALSE"));
        Map<String, EventSpec> encoding = events(
                PROJECTS.get("encoding-write").resolve("EncodingWrite_flag.bum"));
        assertTrue(encoding.get("encode").guards.contains("edge∈Edge"));
        assertFalse(encoding.get("encode").guards.contains("edge=element"));
        String encodingContext = Files.readString(
                PROJECTS.get("encoding-write").resolve("SoapEncodingWrite.buc"), StandardCharsets.UTF_8);
        assertFalse(encodingContext.contains("encodingNamespaceName"));
        assertFalse(encodingContext.contains("decoded"));
        for (String context : List.of("SoapMustUnderstand.buc", "SoapVersionMismatch.buc", "SoapSenderMalformed.buc")) {
            String text = Files.readString(PROJECTS.get(context.equals("SoapMustUnderstand.buc")
                    ? "must-understand"
                    : context.equals("SoapVersionMismatch.buc") ? "version-mismatch" : "sender-malformed").resolve(context),
                    StandardCharsets.UTF_8);
            for (String code : List.of(
                    "VersionMismatch", "MustUnderstandCode", "DataEncodingUnknown", "SenderCode", "ReceiverCode")) {
                assertTrue(text.contains("org.eventb.core.identifier=\"" + code + "\""), context + " " + code);
            }
        }
        String bodyContext = Files.readString(
                PROJECTS.get("body-processing").resolve("SoapBodyProcessing.buc"), StandardCharsets.UTF_8);
        assertFalse(bodyContext.contains("MustUnderstandCode"));
    }

    @Test
    void rejectedFormulasStayRecorded() throws Exception {
        String registry = registry();
        Set<String> recorded = EventBText.check(PROJECTS.get("must-understand"), registry, "soap:EventB-rec-");
        for (String id : List.of(
                "soap:EventB-rec-relay-kept",
                "soap:EventB-rec-process-all",
                "soap:EventB-rec-round-trip",
                "soap:EventB-rec-namespaces",
                "soap:EventB-rec-encoding-ns",
                "soap:EventB-rec-xop",
                "soap:EventB-rec-mtom-receive",
                "soap:EventB-rec-mep",
                "soap:EventB-rec-rpc-fault",
                "soap:EventB-rec-reinsert")) {
            assertTrue(recorded.contains(id), id);
        }
        assertTrue(registry.contains(RELAY_REJECTION));
        assertTrue(registry.contains(UNIVERSAL_REJECTION));
        assertTrue(registry.contains(NAMESPACE_REJECTION));
        assertTrue(registry.contains(ROUND_TRIP_REJECTION));
        assertEquals(RELAY_REJECTION, rejection(() -> EventBText.parseAssignment(
                "kept ≔ (relayable ∩ ignored) ∪ reinserted")));
        assertEquals(UNIVERSAL_REJECTION, rejection(() -> EventBText.parsePredicate(
                "∀b·(b∈mandatory⇒understood(b)=TRUE)")));
        assertEquals(NAMESPACE_REJECTION, rejection(() -> EventBText.parsePredicate(
                "∀n·(n∈before⇒n∈after)")));

        Path dir = Files.createTempDirectory("soap-round-trip");
        Files.writeString(dir.resolve("SoapEncodingWrite.camille"), """
                context SoapEncodingWrite
                sets
                  Element
                  Graph
                constants
                  decoded
                axioms
                  @decoded decoded∈Element→Graph
                end
                """, StandardCharsets.UTF_8);
        Path generated = CamilleProject.generate(dir);
        IllegalArgumentException untyped = assertThrows(IllegalArgumentException.class,
                () -> EventBText.check(generated, registry, "soap:EventB-enc-"));
        assertEquals(ROUND_TRIP_REJECTION, untyped.getMessage());
    }

    @Test
    void sentencesLeftInOwlNameTheReason() throws Exception {
        String registry = registry();
        assertDoesNotImportAReasonedModule(registry);
        Set<String> ids = EventBText.check(PROJECTS.get("encoding-write"), registry, "soap:EventB-owl-");
        for (String id : List.of(
                "soap:EventB-owl-roles",
                "soap:EventB-owl-envelope",
                "soap:EventB-owl-one-fault",
                "soap:EventB-owl-fault-disjoint",
                "soap:EventB-owl-graph",
                "soap:EventB-owl-idref",
                "soap:EventB-owl-conformance")) {
            assertTrue(ids.contains(id), id);
        }
        assertFalse(ids.contains("soap:EventB-enc-encode"));
    }

    private static String rejection(org.junit.jupiter.api.function.Executable executable) {
        return assertThrows(IllegalArgumentException.class, executable).getMessage();
    }

    private static String registry() throws Exception {
        return Files.readString(ROOT.resolve("eventb").resolve("behavior-coverage.ttl"), StandardCharsets.UTF_8);
    }

    private static void assertDoesNotImportAReasonedModule(String registry) {
        assertTrue(registry.contains("owl:imports <" + VOCABULARY + ">"));
        for (String iri : List.of(
                "https://hiltonroscoe.com/ns/gufo/soap#>",
                "https://hiltonroscoe.com/ns/gufo/soap#messaging>",
                "https://hiltonroscoe.com/ns/gufo/soap#adjuncts>",
                "https://hiltonroscoe.com/ns/gufo/soap#mtom>",
                "https://hiltonroscoe.com/ns/gufo/soap#representation>",
                "https://hiltonroscoe.com/ns/gufo/infoset#>")) {
            assertFalse(registry.contains("owl:imports <" + iri), iri);
        }
    }

    private static Set<String> walk(Path machine, List<String> variables, java.util.function.Predicate<Map<String, String>> glue)
            throws Exception {
        Map<String, EventSpec> specs = events(machine);
        Map<String, String> start = apply(new LinkedHashMap<>(), specs.get("INITIALISATION").actions);
        Set<String> seen = new LinkedHashSet<>();
        ArrayDeque<Map<String, String>> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            Map<String, String> state = pending.remove();
            String key = key(variables, state);
            if (!seen.add(key)) {
                continue;
            }
            assertTrue(glue.test(state), key);
            for (EventSpec event : specs.values()) {
                if (event.label.equals("INITIALISATION") || !enabled(event, state, variables)) {
                    continue;
                }
                pending.add(apply(state, event.actions));
            }
        }
        return seen;
    }

    private static boolean enabled(EventSpec event, Map<String, String> state, List<String> variables) {
        for (String guard : event.guards) {
            if (guard.contains("∈") || !guard.contains("=")) {
                continue;
            }
            int eq = guard.indexOf('=');
            String left = guard.substring(0, eq);
            String right = guard.substring(eq + 1);
            if (!variables.contains(left)) {
                continue;
            }
            if (!right.equals(state.get(left))) {
                return false;
            }
        }
        return true;
    }

    private static Map<String, String> apply(Map<String, String> state, List<String> actions) {
        Map<String, String> next = new LinkedHashMap<>(state);
        for (String action : actions) {
            if (action.contains(":∈")) {
                throw new AssertionError("concrete action is nondeterministic: " + action);
            }
            int becomes = action.indexOf(" ≔ ");
            if (becomes < 0) {
                throw new AssertionError("unparsed action " + action);
            }
            next.put(action.substring(0, becomes), action.substring(becomes + " ≔ ".length()));
        }
        return next;
    }

    private static String key(List<String> variables, Map<String, String> state) {
        return variables.stream().map(state::get).collect(Collectors.joining(","));
    }

    private static Map<String, EventSpec> events(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, EventSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, EventSpec> specs) {
        if (element.getTagName().endsWith(".event")) {
            String label = element.getAttribute("org.eventb.core.label");
            specs.put(label, eventSpec(label, element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static EventSpec eventSpec(String label, Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new EventSpec(label, guards, actions, refines);
    }

    private record EventSpec(String label, List<String> guards, List<String> actions, String refines) {
    }
}
