# Clause-to-phase map

SOAP Version 1.2. The tracked edition is Part 1: Messaging Framework (Second Edition), W3C Recommendation 27 April 2007, pinned as `references/REC-soap12-part1-20070427.html`. The family recommendations pinned beside it are Part 2: Adjuncts (Second Edition), 27 April 2007; SOAP Message Transmission Optimization Mechanism, 25 January 2005; and Resource Representation SOAP Header Block, 25 January 2005. No corrigendum file is pinned. A "latest version" link beside a dated entry is not a different edition.

This map is the edition test and the phase list. It is written before any domain axiom. Module comments copy the row they use.

## Edition test

The cited edition is the bibliographic entry. The strings match only for the same document, edition, and date, and the entry is not an implementation-defined alternative. Same edition is an import only when no owner axiom is false. gUFO-Infoset at `79df01ee3c2f90f9bda295dac64bb0a4145d7ff6` has modeled edition `XML Information Set (Second Edition), 4 February 2004`. gUFO-XSD structures at `8382c64c0db3ab3e34429a59ae107d6497d73014` has modeled edition `W3C XML Schema Definition Language (XSD) 1.1 Part 1: Structures, W3C Recommendation 5 April 2012`. The datatypes ontology it records has modeled edition `W3C XML Schema Definition Language (XSD) 1.1 Part 2: Datatypes, W3C Recommendation 5 April 2012`.

| Document | Cited edition | Modeled edition | Row |
|---|---|---|---|
| XML Information Set | XML Information Set (Second Edition), 4 February 2004. The entry prints the day as 04 February 2004. MTOM prints 04 Feb 2004. Same document, same edition, same date. The latest-version link is not another edition. | XML Information Set (Second Edition), 4 February 2004 | Import `https://hiltonroscoe.com/ns/gufo/infoset#` and `https://hiltonroscoe.com/ns/gufo/infoset#information-items`. No owner axiom is false of an envelope, header, body, fault, or header-block element information item: each is an abstract description of an element, not the markup, and it stays disjoint from the other item kinds. Narrow those classes. Do not redeclare an information item. |
| XSD structures | XML Schema Part 1: Structures Second Edition, 28 October 2004 | W3C XML Schema Definition Language (XSD) 1.1 Part 1: Structures, W3C Recommendation 5 April 2012 | T2. Different edition and date. Citation. Not an import. Not a subclass. No schema component is declared in this namespace. |
| XSD datatypes | XML Schema Part 2: Datatypes Second Edition, 28 October 2004 | W3C XML Schema Definition Language (XSD) 1.1 Part 2: Datatypes, W3C Recommendation 5 April 2012 | T2. Different edition and date. Citation. Not an import. Not a subclass. No datatype class is declared here. The 2004 edition has no ontology. Encoding leaves that need it are recorded and name that missing owner. |
| XML 1.0 | Extensible Markup Language (XML) 1.0 (Fourth Edition), 16 August 2006 | XML 1.0 Fifth Edition, 26 November 2008 | T2. Citation. Not an import. Not a subclass of an element. The envelope is an element information item. |
| Namespaces in XML | Namespaces in XML (Second Edition), 16 August 2006 | Namespaces in XML 1.0 Third Edition, 8 December 2009 | T2. Citation. Not an import. |
| XML Base | XML Base, 27 June 2001 | XML Base (Second Edition), 28 January 2009 | T2. Citation. Not an import. This ontology does not declare a base-URI quality. Section 6 says SOAP defines none and uses the cited XML Base. |
| RFC 3986 | RFC 3986, January 2005. Same document and date as the modeled edition. | RFC 3986, STD 66, January 2005 | Same edition, and an owner axiom is false. `uri:URI` matches the generic URI syntax. Section 6 allows a value in the envelope and encoding namespaces to be relative or absolute, and a relative value does not match that syntax. Not an import. Not a subclass. `soap:UriValue` is the SOAP value. `markup:alignsWith` names that axiom. |
| RFC 2396 | RFC 2396, August 1998, cited by MTOM and the representation header | RFC 3986, STD 66, January 2005 | T2. Citation. Not an import under the 2396 name. |
| RFC 3987 | RFC 3987, January 2005, informative | an IRI ontology exists for that date | T4. The reference tells a sender how to encode an IRI as a URI. `soap:UriValue` is not that IRI. Not an import of `https://hiltonroscoe.com/ns/gufo/iri#`. |
| XOP | XML-binary Optimized Packaging, 25 January 2005 | no repository | T4. Not an import of `https://hiltonroscoe.com/ns/gufo/xop#`. No XOP class is declared here. Packaging leaves name that missing owner. |
| RFC 2119, RFC 2616, RFC 3023, RFC 2387, RFC 1900 | the dated RFC in the entry | none | T4. Citation. |
| SOAP 1.1 | the Note whose this-version URL is 8 May 2000 | none | T4. The version-transition procedure is recorded. |
| Attachment Feature, optimized-serialization use cases, media types in XML | Note 8 June 2004, Working Draft 8 June 2004, Working Draft 2 November 2004 | none | T4. Not axiomatized. |
| Part 1 of 24 June 2003 | the edition MTOM and the representation header name | this ontology models the Second Edition of 27 April 2007 | No separate ontology of the 2003 edition. Not a second namespace. |
| Part 2, MTOM, representation header | the pinned family recommendations | this ontology | Encoded here. Not an import of another SOAP namespace. |

Catalog `dependsOn` is the queue edge to infoset and to XSD structures. It is not by itself an `owl:imports`. The infoset row is an import. The XSD row is not.

## Phases

| Phase | Module | What it holds |
|---|---|---|
| P1 | `ontology/foundational.ttl` | Spine. Imports gUFO, markup, and the information set. No domain class. |
| P2 | `ontology/messaging.ttl` | Part 1. The envelope infoset, nodes, roles, features, exchanges, bindings, faults. |
| P2 | `ontology/adjuncts.ttl` | Part 2. The data graph, encoding attributes, RPC, features, the HTTP binding. |
| P2 | `ontology/mtom.ttl` | The optimization feature and the HTTP optimization feature. Not an XOP package. |
| P2 | `ontology/representation.ttl` | The representation header block. |
| P2 | `ontology/alignment.ttl` | The one `markup:alignsWith` triple. |
| P2 | `ontology/citations.ttl` | Citation records. Imports the citation vocabulary. The spine does not. |

A classifying class is a `gufo:Type` and uses `gufo:categorizes`. Its instances subclass the categorized base type. There is no local classifies property. `soap:HeaderBlockType` categorizes `soap:HeaderBlock`. `soap:MessageExchangePattern` categorizes `soap:MessageExchange`.

A SOAP node is an object. A message exchange, a processing run, a relay, and an optimized transmission are events. The envelope and the graph are not those events. A URI value is an abstract individual. A feature and a binding are rule-sets. A processing failure is a situation.

Leaves are the extractor's leaf headings. Coverage is `ontology/coverage.ttl`. A recorded leaf names an expressivity limit or a missing owner. The block order, the relay rewrite, MEP state machines, the HTTP state tables, the encoding mapping, and the XOP package are recorded for that reason.
