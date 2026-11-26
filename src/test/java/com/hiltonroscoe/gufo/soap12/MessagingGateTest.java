package com.hiltonroscoe.gufo.soap12;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CoverageSpec;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Domain modules. The infoset is imported. XSD 1.1, XOP, and the URI ontology are not.
 */
class MessagingGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/soap#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void messagingPassesTheGlobalGate() throws Exception {
        var files = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/messaging.ttl"),
                ROOT.resolve("ontology/adjuncts.ttl"),
                ROOT.resolve("ontology/mtom.ttl"),
                ROOT.resolve("ontology/representation.ttl"),
                ROOT.resolve("ontology/alignment.ttl"),
                ROOT.resolve("ontology/foundational-abox.ttl"),
                ROOT.resolve("ontology/messaging-abox.ttl"));
        for (Path file : files) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            for (String iri : List.of(
                    "https://hiltonroscoe.com/ns/gufo/xsdstr#",
                    "https://hiltonroscoe.com/ns/gufo/xsddt#",
                    "https://hiltonroscoe.com/ns/gufo/xop#",
                    "https://hiltonroscoe.com/ns/gufo/uri#",
                    "https://hiltonroscoe.com/ns/gufo/iri#",
                    "https://hiltonroscoe.com/ns/gufo/xml#",
                    "https://hiltonroscoe.com/ns/gufo/xmlns#",
                    "https://hiltonroscoe.com/ns/gufo/xmlbase#",
                    "https://hiltonroscoe.com/ns/gufo/citation#",
                    "https://hiltonroscoe.com/ns/gufo/coverage#")) {
                assertFalse(text.contains("owl:imports <" + iri + ">"), file + " " + iri);
            }
            assertFalse(text.contains("soap:classifies"), file.toString());
            assertFalse(text.contains("alignsWith a owl:ObjectProperty"), file.toString());
        }
        String alignment = Files.readString(ROOT.resolve("ontology/alignment.ttl"), StandardCharsets.UTF_8);
        assertTrue(alignment.contains("uri:URI matches the generic URI syntax"), alignment);
        assertTrue(alignment.contains("markup:alignsWith"), alignment);

        var cqs = CqCatalog.read(ROOT.resolve("cq/messaging-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = sibling("gufo-markup", "ontology/foundational.ttl");
        Path infoset = sibling("gufo-infoset", "ontology/foundational.ttl");
        Path items = sibling("gufo-infoset", "ontology/information-items.ttl");
        for (Path required : List.of(markup, infoset, items)) {
            assertTrue(Files.isRegularFile(required), "sibling ontology is required and was not found: " + required);
        }

        var coverage = new CoverageSpec(
                ROOT.resolve("ontology/clauses.ttl"),
                ROOT.resolve("ontology/coverage.ttl"),
                null, null, null,
                ROOT.resolve("ontology/provisions.tsv"));
        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/infoset#", infoset),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/infoset#information-items", items)),
                List.of(Bundled.gufoShapes()), cqs, coverage);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static Path sibling(String repo, String relative) {
        return ROOT.resolve("..").resolve(repo).resolve(relative).normalize();
    }
}
