# gUFO-SOAP 1.2

A gUFO specification ontology. Namespace `https://hiltonroscoe.com/ns/gufo/soap#`. Turtle prefix `soap`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary. Glossary generation, content-model automata, and infoset lowering are not part of the harness. Add them here only when this specification needs them.


The tracked edition is SOAP Version 1.2 Part 1: Messaging Framework (Second Edition), W3C Recommendation 27 April 2007. The same repository encodes Part 2: Adjuncts (Second Edition), 27 April 2007; SOAP Message Transmission Optimization Mechanism, 25 January 2005; and Resource Representation SOAP Header Block, 25 January 2005. The pinned copies are in `references/`. The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file there and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. `gufo-harness-html` is already a test dependency. A PDF edition adds `com.hiltonroscoe.gufo:gufo-harness-pdf` and is not part of that comparison.

The message information model imports the XML Information Set (Second Edition), 4 February 2004. XML Schema Part 1 and Part 2 Second Edition, 28 October 2004, are a different edition from the 5 April 2012 models and are not imported. RFC 3986 is the same date, and the generic-URI-syntax axiom is false of a SOAP value that may be relative, so the URI ontology is not imported. `soap:UriValue` aligns with `uri:URI`. XOP stays a citation. `https://hiltonroscoe.com/ns/gufo/xop#` is not imported.

## Event-B

The messaging module is the closure for Part 1 processing. It imports the spine, and the spine imports gUFO, markup, and the information set. Adjuncts, MTOM, and the representation header import only the spine, so a class declared in the messaging module is not a carrier for those three. Markup and the information set are already upstream and are not restated. The information set has no Event-B model.

`eventb/behavior-coverage.ttl` is the clause-by-clause record. It imports only `https://hiltonroscoe.com/ns/gufo/eventb-coverage#`. No reasoned module imports that vocabulary. Camille text under `eventb/` is the source. A Rodin save is not committed.

Six developments are flag refinements. Each is one context, one abstract machine, and one concrete machine.

- `eventb/must-understand/` — `soap:MessageProcessing` stops when one targeted mandatory header block, with the attribute on the header block itself, is not understood. The MustUnderstand code is a guard. The five standard fault codes are copied because that guard names one of them. Section 2.6 step 3 is this existential. It is not the requirement to process every mandatory block.
- `eventb/version-mismatch/` — an unsupported envelope version ends in `versionFaulted`, with VersionMismatch as a guard.
- `eventb/sender-malformed/` — any other malformation of a supported envelope ends in `senderFaulted`, with Sender as a guard. The after-state is not `versionFaulted`, so this machine does not refine the version machine.
- `eventb/body-processing/` — the ultimate receiver processes the body when the mustUnderstand fault was not generated. Header and body order stays discretionary, so the event does not require the headers to have been processed already.
- `eventb/relay-forward/` — a forwarding intermediary relays when processing generated no fault and forwarding is required. That is the enablement in section 2.6 step 5. It does not state which header blocks are kept.
- `eventb/encoding-write/` — an encoding run pairs a graph edge with an element information item and leaves the two distinct. The SOAP encoding namespace individual is declared in messaging, which the adjuncts module does not import.

Sentences left recorded, rather than weakened to a Boolean:

- The forwarding subset `kept ≔ (relayable ∩ ignored) ∪ reinserted` is rejected: `not Event-B text at '∪' in kept ≔ (relayable ∩ ignored) ∪ reinserted`.
- Processing every mandatory header block is rejected: `not Event-B text at '∀' in ∀b·(b∈mandatory⇒understood(b)=TRUE)`.
- Preserving every in-scope namespace item is rejected: `not Event-B text at '∀' in ∀n·(n∈before⇒n∈after)`.
- The encoding round trip `decoded∈Element→Graph` is rejected: `SoapEncodingWrite does not type constant decoded`. A relation into BOOL would allow one element to decode to more than one graph.

Roles, envelope cardinalities, the single fault, the fault element disjoint from processing failure, graph shape, and the id/ref match stay in the OWL modules. They are not phases. Optional header and body order, other roles, Upgrade and NotUnderstood headers, optional relayed-infoset edits, the choice among encodings, and decoding faults name no single after-state. MEP responses, HTTP binding messages, RPC fault codes, the RPC body, representation reinsertion, the reconstructed MTOM envelope, the XOP package, and the 28 October 2004 datatypes are outside the closure of the module that states them.


```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` is the question list. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. The sibling checkout `../gufo-markup` supplies the markup import.

Definitions in the Turtle are original wording. `soap:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.


```
references/                    pinned edition (PDF files are gitignored)
ontology/foundational.ttl      spine. Imports gUFO, markup, and the information set. No domain class
ontology/messaging.ttl         Part 1 classes
ontology/adjuncts.ttl          Part 2 classes
ontology/mtom.ttl              optimization feature
ontology/representation.ttl    representation header block
eventb/                        Camille developments and the coverage registry
ontology/alignment.ttl         soap:UriValue aligns with uri:URI
ontology/citations.ttl         edition records. Imports the citation vocabulary
ontology/clauses.ttl           leaf manifest
ontology/coverage.ttl          one Coverage- entry per leaf
ontology/extracted-manifest.txt  re-extraction of references/, absent until an edition is pinned
ontology/provisions.tsv        requirement rows from that extraction
cq/                            competency-question catalogs the gate executes
docs/clause-map.md             clause to phase map, written before any class
tests are under src/test/java
skills/ontology-inconsistency-triage/
ci/gate.ps1
```

Write the clause map before adding a class. Generation declares no domain class. Do not fill the empty spine with a `gufo:Kind` of `gufo:Object`. For each construct that also exists in another ontology, record import, subclass, alignment, citation, or a shared third ontology in the module comment before the axiom. Modules of this specification import one another. Do not add classes to another specification's namespace.

Each later phase is one module, one A-box, one catalog, and one gate test. A normative production is encoded, or recorded with a rationale that names an expressivity limit.
