# Changelog
All notable changes to this project will be documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).


## [14.0.0-SNAPSHOT] - Unreleased

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-13.0.0...HEAD)

### Added

* Added the `automata-serialization-json` module for (de-)serializing various automaton types from/to JSON.

### Changed

* `NearLinearEquivalenceTest` no longer supports the `ignoreUndefinedTransitions` option. The flag is incompatible with the underlying algorithm and the previous implementation may have missed separating words iff the flag was set to `true`.
* `DeterministicEquivalenceTest` now supports an `ignoreUndefinedTransitions` flag for computing separating words on partial automata.

### Fixed

* `IncrementalConstruction#findSeparatingWord` has been fixed for several DAG-based variations. Previous implementations may not have found separating words even though they existed.

### Removed

* The archetype `net.automatalib.archtypes:basic` has been removed.


## [13.0.0] - 2026-08-12

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.12.1...automatalib-13.0.0)

### Added

* A new formalism for *Mealy machines with local timers* (MMLTs) including means for conformance testing and equivalence checking has been added (thanks to [Paul Kogel](https://github.com/pdev55)).
* With the introduction of `MMLT`s which are finite-state systems structurally but infinite-state systems semantically, AutomataLib now more rigorously distinguishes between these two concepts by introducing (and at some points requiring) specific `{Finite,}Semantics` types. Both concepts are conveniently accessible via new `RegularAutomaton` types. For automaton types that are inherently finite-state (e.g., `DFA`s, `MealyMachine`s, etc.), this should not require any refactoring.
* Added a new `automata-serialization-mata` module for serializing (explicit) NFAs in the `.mata` format as used by the [mata library](https://github.com/VeriFIT/mata).
* `automata-modelchecking-m3c` now supports ARM-based macOS systems.
* `automata-modelchecking-m3c` can now be included in jlink images.
* Added `KWay{State,Transition}CoverTestsIterator`s to `automata-util` as a new means for conformance testing.
* Added `CollectionUtil#allCombintationsIterator` and `CollectionUtil#allPermutationsIterator` for computing k-combinations and k-permutations.
* Added `NFAs#canonize` to canonize NFAs via [Brzozowski's algorithm](https://en.wikipedia.org/wiki/DFA_minimization#Brzozowski's_algorithm).
* Added a DOT parser for `ContextFreeModalProcessSystem`s.
* For nondeterministic model types, `DOTParsers` now contains methods that accept an initial node prefix, in case the number of initial nodes is not known beforehand.

### Changed

* AutomataLib shifted version numbers to more prominently communicate breaking changes with major versions.
* AutomataLib now requires Java 17 at runtime.
  * The following classes have been refactored to `record`s:
    * `BricsTransitionProperty`
    * `TransitionEdge{,.Property}`
    * `ProbabilisticOutput`
    * `LTSminVersion`
  * The following class hierarchies have been made `sealed`:
    * `CommonAttrs`
    * `CommonStyles`
* `SEVPA`s have been adjusted to the new structure/semantics split, by now implementing `UniversalAutomaton` and `DeterministicSemantics`.
* `AbstractDDSolver` no longer implements the `ModelChecker` interface to prevent possible conflicts with how systems are managed (an `AbstractDDSolver` is inherently linked to a specific CFMPS instance, whereas a `ModelChecker` should handle arbitrary ones). Instead, obtain M3C-based model checkers via the new `M3CChecker` factory.
* `IncrementalConstruction#asTransitionSystem` now returns a finite automaton view. This is in line with `#asGraph` which already required a finite representation before.
* The `IntAbstraction` interfaces have been moved to their respective implementations in the `net.automatalib.automaton.abstraction` package.
* The `ShrinkableAutomaton` interface has been replaced with the `Shrinkable` concept.
* The `compute{State,Suffix,}Output` concepts from `Det{Suffix,}OutputAutomaton` have been lifted to infinite-state transition systems. As part of this refactoring, some inconsistencies have been addressed. Previously, for `Word`-output systems, `computeSuffixOutput` threw an `UndefinedPropertyAccessException` if the prefix traversed an undefined transition but not if the suffix did (here, the output would only be cut short). Now, both methods simply early-exit output computation. Furthermore, these changes also include the following renamings:
  * `DetOutputAutomaton` -> `DeterministicOutputAutomaton`
  * `DetSuffixOutputAutomaton` -> `DeterministicSuffixOutputAutomaton`
  * `DeterministicOutputTS` -> `DeterministicTraceableTS`
* `ProcessUtil#invokeProcess` now handles consumers for stdout and stderr separately.
* `RandomAutomata#randomDeterministic` has been renamed to `RandomAutomata#randomRegularDeterministic`.

### Removed

* `IOUtil#copy(Reader, Writer)` has been removed. Use `Reader#transferTo(Writer)` instead.
* `JVMUtil` has been removed. Use `Runtime.version().feature()` for its previously (only) provided method.
* `StackState#SINK` has been removed as procedural systems now better handle undefined transitions.
* `DFAs#minimize` has been removed. Use `HopcroftMinimizer#minimizeDFA` instead.

### Fixed

* `SPAConverter.ConversionResult` is now publicly accessible.


## [0.12.1] - 2025-03-11

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.12.0...automatalib-0.12.1)

### Fixed

* Updated links to the JUNG documentation.
* Updated dead links to the FSM format (see #87).
* Fixed a bug in the index computation of `DeterministicEquivalenceTest` (see #88).


## [0.12.0] - 2025-02-04

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.11.0...automatalib-0.12.0)

### Added

* AutomataLib now supports JPMS modules. Many of the artifacts now provide a `module-info` descriptor with the exception of `automata-brics` and `automata-jung-visualizer` which do not have modular dependencies and only provide an `Automatic-Module-Name` in their respective `MANIFEST.MF`s. As a consequence of this, the distribution artifacts (for Maven-less environments) also only provide an `Automatic-Module-Name`. Note that while this is a Java 9+ feature, AutomataLib still supports Java 8 byte code for the remaining class files.
* Added `TabakovVardiRandomAutomata` that allows for creating Tabakov-Vardi random automata, in particular, NFAs (thanks to [John Nicol](https://github.com/jn1z)).
* Added (de-) serializers for the BA format supported by tools such as SPOT, RABIT, Walnut, etc. (thanks to [John Nicol](https://github.com/jn1z)).
* Added Valmari's algorithm for solving the coarsest relational partition problem in O(m + log n). This includes utility classes such as `ValmariInitializers` and `ValmariExtractors` for, e.g., convenient quotienting of NFAs via bi-similarity.

### Changed

* The JPMS support introduces several changes:
  * You now require at least a JDK 11 to build AutomataLib.
  * We use modules to better structure the aggregated JavaDoc. Since there exist breaking changes between Java 8 and Java 9 regarding documentation (see package-list vs. element-list), you can no longer link against the AutomataLib documentation on JDK 8 builds.
  * Split packages had to be refactored. This mainly concerns code from the `automata-core` artifact whose packages have been extended by a `.impl` suffix. This somewhat reverts the refactorings of the previous release (sorry for the back and forth) but since it only affects import statements, it should be fairly easy to address with IDE automation.
* The `Alphabets#toGrowingAlphabetOrThrowException` method has been moved to `Alphabet#asGrowingAlphabetOrThrowException` so that one does not require an `automata-core` dependency for a simple cast.
* The `AutomatonBuilderImpl#withStateProperty` method has had its parameter order flipped.
* The `AWUtil` class has been moved from `net.automatalib.common.util.array` to `net.automatalib.common.smartcollection` (in the `automata-commons-smartcollections` artifact).
* The `ArrayStorage` and `ArrayUtil` classes have been moved from `net.automatalib.common.smartcollection` to `net.automatalib.common.util.array` (in the `automata-commons-util` artifact).
* `CollectionsUtil#allTuples` has been moved to `IterableUtil#allTuples`.
* `CollectionsUtil#cartesianProduct` has been moved to `IterableUtil#cartesianProduct`.
* `CollectionsUtil` has been renamed to `CollectionUtil`.
* The `DirectPowersetDTS` class has been renamed to `PowersetView`.
* The `FormatException` is now a checked exception because we can [reasonably expect clients to recover from this error](https://docs.oracle.com/javase/tutorial/essential/exceptions/runtime.html). Furthermore, all parsing-related code has been aligned to use the `FormatException` instead of leaking implementation details (such as the `ParseException`s generated by JavaCC).
* The `MutableGraph` class has been aligned with its `MutableAutomaton` counterpart in that we no longer force nullable edge properties (see removed section). Furthermore the graph implementations have been renamed accordingly:
  * `{,Abstract}Compact{,Bidi}Graph` has been renamed to `{,Abstract}CompactUniversal{,Bidi}Graph`.
  * `CompactGraph` now is a graph with void node properties and edge properties, i.e., it only stores adjacency information.
* `OneSEVPAMinimizer` has been moved from `net.automatalib.util.minimizer` to `net.automatalib.util.automaton.minimizer`.
* The `PaigeTarjanMinimization` class (including all supporting classes such as `PaigeTarjanInitializers`) has been removed because, despite its name, the class never implemented Paige-Tarjan's algorithm for solving the *relational* coarsest partition problem but the functional one instead. Most of the previous functionality has been migrated to the (now correctly named) `HopcroftMinimizer` class.
* The serializers have been overhauled to allow for better integration of custom automaton types (especially when parsing). Some of the changes introduce new factory methods which may require some refactoring but the previous functionality is still available. As a part of this streamlining, many parsers no longer automatically un-compress or buffer the input streams to reduce overhead. The need for this can be determined best where the streams are created (in user-land).
* The `RecursiveADSNode#{get,set}HypothesisState` methods have been renamed to `RecursiveADSNode#{get,set}State`. Furthermore, `getState()` and `getSymbol()` no longer return null but throw an UnsupportedOperationException in case of an illegal access.
* The `ResizingArrayStorage` class has been merged with `ArrayStorage`.
* The `SimpleMapGraph` class no longer implements `ShrinkableGraph` since it cannot correctly implement `createDynamicNodeMapping()`.
* The `Visualization` factory has been moved from the `automata-core` artifact to the `automata-api` artifact. Furthermore, the previous `DummyVP` has been replaced with a `NoopVP` that does not show a swing window anymore when no proper VisualizationProvider is configured but instead logs an error message. This allows us to drop the `java.desktop` (module) dependency for headless setups and only require it in actual visualizers (DOT, JUNG, etc.).
* AutomataLib's settings have been carved out in a separate `automata-commons-settings` module.
* The `net:automatalib.tooling:automata-build-tools` module has been renamed to `net.automatalib:automata-build-config`.

### Removed

* The `BlockAutomaton` has been removed from Béal-Crochemore's minimization algorithm. The class never was a full automaton (in the AutomataLib sense) and could not become one without access to the original automaton at which point the transformations are the same as already implemented in the `Automata` class.
* The method `Covers#incrementalStructuralCover` has been removed because it is not possible to correctly compute the set without a distinction between state cover and transition cover elements. Users may use `Covers#incrementalCover` instead.
* The method `DeterministicEquivalenceTest#findSeparatingWordLarge` has been removed. The normal `findSeparatingWord` method now correctly adapts to various sizes.
* The methods `xor`, `impl`, `equiv`, and `combine` of `NFAs` have been removed since the product automaton constructions do not correspond to the respective language operations.
* The method `MutableGraph#connect(N source, N target)` has been removed. If you want to explicitly set a `null` property, you may denote your edge property type as `@Nullable` and use `connect(N source, N target, EP property)` accordingly. The same goes for `MutableGraph`'s `IntAbstraction`.
* `SimpleTS#getSuccessors(S state, Iterable<? extends I> input)` has been removed. In order to traverse a (non-deterministic) transition system, use `TransitionSystem#powersetView` instead.
* `TAFParseDiagnosticListener` has been removed. Reporting is now done via (slf4j) logging.
* The `net.automatalib:automata-serialization-core` artifact has been dropped. Its contents are now part of the `net.automatalib:automata-api` artifact.

### Fixed

* Fixed a bug in `SBAs#toCFMPS` which would allow the returned view to reach a final node on a non-return symbol.
* Fixed (another) inconsistency bug in `Incremental*DAGBuilder`s.
* The `AUTParser` now correctly reads non-deterministic automata.
* The `TAFParsers` now correctly support wildcard transition definitions for DFAs.


## [0.11.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.11.0) - 2023-11-06

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.10.0...automatalib-0.11.0)

### Added

* Added the incremental `AdaptiveMealyBuilder` that allows for overriding previous traces (#56, thanks to [Tiago Ferreira](https://github.com/tiferrei)).
* Added modal transition systems (MTSs) including related utilities such as composition, conjunction, refinement (thanks to [Marc Jasper](https://github.com/mjasper), [Maximilian Schlüter](https://github.com/Conturing), and [David Schmidt](https://github.com/dvs23)).
* Added the M3C model-checker for verifying µ-calculus and CTL formulas on context-free modal process systems (thanks to [Alnis Murtovi](https://github.com/AlnisM)).
* Added the ability to M3C to generate witnesses for negated safety properties (thanks to [Maximilian Freese](https://github.com/Viperish-byte)).
* Added support for procedural systems (SPAs, SBA, SPMMs) as well as related concepts such as verification, testing, and transformations thereof (thanks to [Markus Frohme](https://github.com/mtf90)).
* Added `SubsequentialTransducer` interface and implementations/utilities (thanks to [Markus Frohme](https://github.com/mtf90)).

### Changed

* Refactorings
  * Many AutomataLib packages have been refactored from plural-based keywords to singular-based keywords. Some examples are
    * renamed `net.automatalib.automata.*` to `net.automatalib.automaton.*`.
    * renamed `net.automatalib.automata.concepts.*` to `net.automatalib.automaton.concept.*`.
    * renamed `net.automatalib.automata.graphs.*` to `net.automatalib.automaton.graph.*`.
    * renamed `net.automatalib.automata.helpers.*` to `net.automatalib.automaton.helper.*`.
    * renamed `net.automatalib.automata.transducers.*` to `net.automatalib.automaton.transducer.*`.
    * renamed `net.automatalib.graphs.*` to `net.automatalib.graph.*`.
    * renamed `net.automatalib.graph.concepts.*` to `net.automatalib.graph.concept.*`.
    * renamed `net.automatalib.graph.helpers.*` to `net.automatalib.graph.helper.*`.
    * renamed `net.automatalib.ts.acceptors.*` to `net.automatalib.ts.acceptor.*`.
    * renamed `net.automatalib.settignssources.*` to `net.automatalib.settingsource.*`.
    * renamed `net.automatalib.words.*` to `net.automatalib.word.*`.
    * renamed `net.automatalib.commons.smartcollections.*` to `net.automatalib.common.smartcollection.*`.
    * renamed `net.automatalib.commons.util.*` to `net.automatalib.common.util.*`.
    * renamed `net.automatalib.modelcheckers.*` to `net.automatalib.modelchecker.*`.
    * renamed `net.automatalib.util.automata.*` to `net.automatalib.util.automaton.*`.
    * etc.
    
    While this may cause some refactoring, it should only affect import statements as the names of most classes remain identical.
  * Some actual re-namings concern
    * all code around visibly push-down automata which now uses the "vpa" acronym (previously "vpda"). This includes package names, class names and (Maven) module names.
    * many of the `automata-core` packages have been aligned with their corresponding `automata-api` ones which often results in dropping the `.impl` or `.compact` sub-packages.
    * `Alphabet`-related code which has been moved from the `net.automatlib.word` package to the `net.automatalib.alphabet` package.
    * `net.automatalib.automata.transducers.impl.compact.CompactMealyTransition` -> `net.automatalib.automaton.CompactTransition`.
    * `net.automatalib.commons.util.BitSetIterator` -> `net.automatalib.common.util.collection.BitSetIterator`.
    * `net.automatalib.graphs.base.compact.AbstractCompactGraph#getNodeProperties(int)` -> `net.automatalib.graph.base.AbstractCompactGraph#getNodeProperty(int)`.
    * `net.automatalib.graphs.FiniteKTS` -> `net.automatalib.ts.FiniteKTS` and `FiniteKTS` no longer extends the `Graph` interface but the `Automaton` interface and has its type variables re-ordered.
    * `net.automatalib.graphs.FiniteLTS` -> `net.automatalib.graph.FiniteLabeledGraph`.
    * `GraphTraversal#dfIterator` -> `GraphTraversal#depthFirstIterator`.
    * moved the `net.automatalib.incremental.mealy.dynamic.*` classes to `net.automatalib.incremental.mealy`.
    * moved the `net.automatalib.settingssource.*` classes to `net.automatalib`.
    * moved `SupportsGrowingAlphabet` class to `net.automatalib.alphabet`.
    * moved the package `net.automatalib.ts.comp` to `net.automatalib.util.ts.comp` in the `automata-util` module.
    * moved `TS#bfs{Order,Iterator}` to `TSTraversal#breadthFirst{Order,Iterator}`.
* `AbstractOneSEVPA` no longer implements the `Graph` interface, but `SEVPA`s are now `GraphViewable`.
* The `automata-dot-visualizer` module has been refactored and many Swing-related classes have been made package-private. The `DOT` class is now the central factory class to access the functionality of the module. The previous `DOTFrame` (whose functionality is now accessible via, e.g., `DOT#renderDOTStrings`) is now based on a `JDialog` which offers blocking modal semantics (e.g., for debugging purposes).
* The `{Deterministc,NearLinear}EquivalenceTest` classes have become factories that cannot be instantiated anymore and only offer static methods.
* `Graph`'s `adjacentTarget{,Iterator}` (and related) methods have been renamed to `getAdjacentNodes{,Iterator}`.
* Many classes of the `automata-incremental` artifact have been cleaned up to no longer expose internal classes in public interfaces. 
* The `Indefinite{,Simple}Graph` classes no longer have `Collection`-based getters but `Iterable`-based ones since indefinite structures typically cannot specify sizes. The `Collection`-based getters are delegated to the `Graph` class.
* `Minimizer` no longer provides a `getInstance()` method but can be instantiated directly.
* The `OneSEVPA` interface has been generalized to an arbitrary (k-)`SEVPA` interface. The old `OneSEVPA` specialization is still available and unchanged.
* The `OneSEVPAUtils` class has been merged into the `OneSEVPAs` class. 
* The `RandomUtil` class has been made a factory (non-instantiable, only static methods) and its methods now require the random object as first parameter.
* AutomataLib classes no longer implement `Serializable`. We never fully supported the semantics of the interface and never intended to do so. In fact, the old approach failed miserably if any class was involved where we missed an "implements Serializable" statement. In order to prevent confusion by promising false contracts, implementing this markup interface has been removed. Serialization should now be done in user-land via one of the many external (and more optimizable) serialization frameworks such as FST, XStream, etc.
* `ShortestPaths` now offers fewer but less confusing methods. Previously there were methods such as `shortestPath` that took an initial node and multiple target nodes which much better fits to the idea of computing `shortestPath*s*` rather than any shortest path to one of the target nodes. The old behavior can still be replicated with the generic `Predicate`-based versions.
* `StrictPriorityQueue` is now package-private as it is only meant for internal use.
* `Symbol` now has a type-safe user object and id-based `hashcode`/`equals` semantics.

### Removed

* Removed the (package-private) classes `net.automatalib.util.automata.predicates.{AcceptanceStatePredicate,OutputSatisfies,TransitionPropertySatisfies}`.
* Removed the `IndefiniteSimpleGraph#asNormalGraph()` method. Existing code should not need the transformation.
* Removed `AbstractCompactNPGraph`, use `AbstractCompactGraph` instead.
* Removed `AbstractCompactSimpleGraph`. All functionality is provided in `CompactSimpleGraph`.
* Removed `CmpUtil#safeComparator`. Use `Comparators#nullsFirst` or `Comparators#nullsLast` instead.
* Removed `DelegateVisualizationHelper` without replacement. Instead, directly override/extend the `VisualizationHelper` you want to delegate to.
* Removed the DFS-specific `DFSTraversalVisitor` (and related classes) without replacement. Client-code that relied on this class can re-implement the functionality by providing an own implementation of the more general `GraphTraversalVisitor`. See the changes on the `DFSExample` for reference.
* Removed (unused) `DisjointSetForestInt` class without replacement.
* Removed non-static methods on `RandomAutomata` factory (including the `getInstance()` method).
* Removed `net.automatalib.graphs.IndefiniteLTS.java`. By naming, this class should denote a `TransitionSystem` and not a `Graph` structure. However, since `TransitionSystem`s are inherently labeled, this class serves no more real purpose. To re-establish the previous functionality, simply implement `Graph` and `EdgeLabels`.
* The `Stream`-based getters of `Indefinite{,Simple}Graph` have been removed in favor of the `Iterator`-based ones.
* Removed (unused) `SuffixTrie` class without replacement. Similar functionality can be achieved with AutomataLib's incremental module.
* The `automata-dot-visualizer` module has been refactored and many Swing-related classes have been made package-private. The `DOT` class is now the central factory class to access the functionality of the module. The previous `DOTFrame` (whose functionality is now accessible via, e.g., `DOT#renderDOTStrings`) is now based on a `JDialog` which offers blocking modal semantics (e.g., for debugging purposes).

### Fixed

* Fixed a regression in `AbstractLTSminMonitorMealy` regarding BBC (#46).
* Fixed a bug in `CharacterizingSets` which ignored the semantics of acceptors, i.e., not all states of an acceptor could be distinguished solely based on acceptance.
* Fixed a bug in `Covers#transitionCoverIterator` which previously included undefined transitions.
* Fixed a cache consistency bug in various DAG-based incremental builders.


## [0.10.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.10.0) - 2020-10-11

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.9.0...automatalib-0.10.0)

### Added

* All de-serializers now can also parse GZIP'ed contents from either `InputStream`s, `File`s, `URL`s or `byte[]`s.

### Changed

* We overhauled the handling of input and output streams for all (de-)serializers. Input and output streams are no longer closed automatically. This is to prevent asymmetric code where we would close a stream that we haven't opened. This is problematic in cases where e.g. `System.out` is passed as an output stream to simply print a serialized automaton and the `System.out` stream would be closed afterwards. Since input and output streams are usually opened in client-code, they should be closed in client-code as well. We suggest to simply wrap calls to the serializers in a try-with-resource block.
* Due to the DOT parsers rewrite (see **Fixed**), the attribute parsers now receive a `Map<String, String>` instead of a `Map<String, Object>`.
* The `State` class (used by the `OneSEVPA` automaton) no longer supports the notion of a sink state. The `AbstractOneSEVPA` class now conforms with the default semantics of a `DeterministicTransitionSystem` that undefined transitions simply return `null`.

### Removed

* Removed `IOUtil#copy`, `IOUtil#skip`, `NullOutputStream`. Use the Guava equivalents from `ByteStreams` and `CharStreams`.

### Fixed

* Correctly enquote outputs containing whitespaces in `TAFWriter` ([#37](https://github.com/LearnLib/automatalib/issues/37), thanks to [Alexander Schieweck](https://github.com/aschieweck)).
* Fixed a bug in the `Graph` representation of `AbstractOneSEVPA`s ([#39](https://github.com/LearnLib/automatalib/pull/39), thanks to [DonatoClun](https://github.com/DonatoClun)).
* Fixed wrong default values in the overloaded methods of the `Minimizer` class ([#41](https://github.com/LearnLib/automatalib/issues/41)).
* Replaced the 3rd-party DOT parser with our own implementation to fix the issue that multi-edges between nodes were not properly handled.


## [0.9.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.9.0) - 2020-02-05

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.8.0...automatalib-0.9.0)

### Added

* A new alphabet implementation `MapAlphabet` that is based on the old `SimpleAlphabet` but without implementing the `GrowingAlphabet` interface.
* `IntRangeIterator` now implements `PrimitiveIterator.OfInt`.
* A parser for `dot` files has been added and is available in the `automata-serialization-dot` module via the `DOTParsers` factory.
* A new `PaigeTarjanMinimization` factory that offers convenience methods for PaigeTarjan-based automata minimization (with support for e.g. partial automata) has been added.
* Performance improvements for some alphabet implementations (`DefaultVPDAlphabet`, `ListAlphabet`, `{Int,Char}Range`, ...).
* An `LTSminLTLParser` to verify if LTL properties match the expected syntax of LTSmin.
* A `WordCollector` for collecting words from symbol `Stream`s.

### Changed

* Refactored the following packages/classes:
  * `net.automatalib.words.impl.SimpleAlphabet` -> `net.automatalib.words.impl.GrowingMapAlphabet`
  * `net.automatalib.serialization.AutomatonSerializationException` -> `net.automatalib.serialization.FormatException`
  * `net.automatalib.serialization.fsm.parser.FSMParseException` -> `net.automatalib.serialization.fsm.parser.FSMFormatException`
  * `net.automatalib.serialization.taf.parser.TAFParseException` -> `net.automatalib.serialization.taf.parser.TAFFormatException`
  * `net.automatalib.automata.transducers.impl.map.SimpleMapGraph` -> `net.automatalib.graphs.map.SimpleMapGraph`
* The `BackedGeneralPriorityQueue(Class<T> c)` constructor was replaced with a more idiomatic `BackedGeneralPriorityQueue(Supplier<T> s)` constructor.
* The TAF serialization code now forwards (i.e. `throws`) `IOException`s that occur when reading from the various data sources.
* JSR305 annotations have been replaced with checker-framework annotations.
  * AutomataLib now follows checker-framework's convention that (non-annotated) types are usually considered non-null unless explicitly annotated with `@Nullable`.
  * AutomataLib no longer has a (runtime-) dependency on JSR305 (and other `javax.*`) annotations or includes them in the distribution artifact. This now makes AutomataLib compliant with [Oracle's binary code license](https://www.oracle.com/downloads/licenses/binary-code-license.html) and allows AutomataLib artifacts as-is to be bundled in binary distributions with Oracle's JDKs/JREs.

### Removed

* `StringIndexGenerator` has been removed. Its (streamlined) functionality is now available as `Mapping` via `Mappings#stringToIndex` and `Mappings#indexToString`.
* `DelegatingIterator`: If you used this class, switch to Guavas equivalent `ForwardingIterator`.
* `ParameterMismatchException`: Was unused and never thrown.
* `StateIDDynamicMapping`: Equivalent functionality is provided by `ArrayMapping`.
* `ResizingIntArray`: Internal data structure was unused.
* The `VPDAlphabet` interface no longer specifies the `get{Internal,Call,Return}Symbols()` methods, as the `get{Internal,Call,Return}Alphabet()` methods supersede their functionality.
* `PaigeTarjan{Initializers,Extractors}` methods for non `IntAbstraction`s have been removed. You may use the new convenience methods provided by `PaigeTarjanMinimization`.
* Further `@Deprecated` methods have been removed.
* Removed `ProbMealyTransition` and replaced it with the generic `MealyTransition` directly carrying the `ProbabilisticOutput`. It is no longer allowed to pass `null` as transition property.
* Removed `OutputAndLocalInputs`, `StateLocalInputIncrementalMealyTreeBuilder` and `StateLocalInputMealyUtil`. The (LearnLib) code related to inferring partial Mealy machines no longer requires these transformed automata. Whoever used this code for transforming a partial Mealy machine to a complete one, may use `MealyMachines#complete` instead.

### Fixed

* Fixed a bug, where the PaigeTarjan-based minimization would return a wrong automaton when pruning was enabled and the initial automaton was partial.
* Fixed a bug in our Tarjan SCC implementation ([#35](https://github.com/LearnLib/automatalib/pull/35), thanks to [Malte Mues](https://github.com/mmuesly))
* Fixed a bug in the computation of characterizing sets ([#36](https://github.com/LearnLib/automatalib/issues/36)).
* Several (null-related) bugs detected by our ongoing efforts to write tests.


## [0.8.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.8.0) - 2019-02-07

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.7.1...automatalib-0.8.0)

### Added

* Added support for model checking automata using the [LTSmin](https://github.com/utwente-fmt/ltsmin) model checker (thanks to [Jeroen Meijer](https://github.com/Meijuh)).
* Added a `CompactMoore` implementation.
* Added an `AutomatonBuilder` for Moore Machines.
* Added support for adding input symbols to incremental constructions (tree caches, DAG caches).
* Support for Java 11. **Note:** AutomataLib still targets Java 8, and thus needs classes provided by this environment (specifically: annotations from `javax.annotation`). If you plan to use AutomataLib in a Java 11+ environment, make sure to provide these classes. They are not shipped with AutomataLib.

### Changed

* Refactored the following packages/classes:
  * `net.automatalib.automata.transout` -> `net.automatalib.automata.transducers`
  * `net.automatalib.ts.transout` -> `net.automatalib.ts.output`
  * `net.automatalib.util.automata.transout` -> `net.automatalib.util.automata.transducers`
  * `net.automatalib.automata.GrowableAlphabetAutomaton` -> `net.automatalib.SupportsGrowingAlphabet`
* Some runtime properties for dynamically configuring AutomataLib have been renamed. There now exists the `AutomataLibProperty` enum as a single reference point for all available properties.
* Several of the `AbstractCompact*` automata classes have been refactored to share common functionality. While this shouldn't affect its implementations (such as `CompactDFA` or `CompactMealy`) user-land code using the abstract classes may break.
* The `BricsDFA` wrapper previously allowed (via a boolean flag) to trigger determinization of the BRICS automaton. This determinization is now performed automatically if necessary. Instead, the boolean flag now triggers a totalization of the transition function, which allows to properly use `BricsDFA`s in structural equivalence tests (as BRICS automata do not allow to limit their input alphabet to certain characters).
* Adding new symbols to automata (via the `SupportsGrowingAlphabet` interface) now requires the automaton to be initialized with a `GrowingAlphabet` instance. This is to make sure that the user has full control over which alphabet instance should be used instead of AutomataLib making decisions on behalf of the user.

### Removed

* The mutable `Pair` class has been removed. The previously immutable pair class `IPair` has been renamed to `Pair`.
* Some utility classes and functions (especially from the `automata-common-util` package) have been removed without replacement, since equivalent functionality is provided by the Google Guava library we depend on. If you used any of this code, switch to the Guava equivalent.
* `RichArray` has been removed. At least regarding storage, `ArrayStorage` can be used as a replacement.
* `SymbolHidingAlphabet` has been removed without replacement. Changes to the logic of adding new input symbols should no longer make this class necessary.

### Fixed

* Serializers now use platform dependent newlines. This shouldn't affect deserialization code.
* Several bugs detected either by our ongoing efforts to write tests.


## [0.7.1](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.7.1) - 2018-05-11

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.7.0...automatalib-0.7.1)

### Added

* Added `SymbolHidingAlphabet`, which is required for a bugfix release of LearnLib.

### Fixed

* Fixed an issue where initial states were not copied in copy-constructor of NFAs.
* Fixed an NPE when traversing partially defined NFAs.
* Fixed an issue, where input alphabets were unnecessarily wrapped in `SimpleAlphabet`s in compact automata implementations.
* Fixed an out-of-bounds error in incremental automata builders.
* Fixed an error in Paige/Tarjan algorithm for partially defined automata.
* Fixed wrong computation of strongly connected components (see #21).
* General consolidations (typos, wrong documentation, etc.).


## [0.7.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.7.0) - 2018-02-07

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.6.0...automatalib-0.7.0)

### Added

* Added algorithms for computing adaptive distinguishing sequences for Mealy machines.
* Added support for adding alphabet symbols after initial automaton construction.
* Added support for Visibly Push-Down Automata (VPDA) in form of 1-SEVPAs.
* Added (de-)serializers for the AUT format (see [#14](https://github.com/LearnLib/automatalib/issues/14)).
* Added lazy (iterator based) methods for computing state- and transition covers, W-Method and Wp-Method tests.
* Added a serializer for the SAF format.

### Changed

* Refactored the Maven artifact and Java package structure. Have a look at the [List of AutomataLib Artifacts](https://github.com/LearnLib/automatalib/wiki/List-of-AutomataLib-Artifacts) for an updated overview of available artifacts. In general, no functionality should have been removed (except of code marked with `@Deprecated`). The easiest way to migrate your code to the new version is probably by using the Auto-Import feature of your IDE of choice.

  The non-trivial refactorings include:
  * API methods no longer use wildcards in generic return parameters. This allows your code to not having to deal with them.
  * The visualization facade has been generified. Any `getGraphDOTHelper()` related code has been renamed to the more general `getVisualizationHelper()` terminology. The `Visualization` class now works by providing either the `automata-dot-visualizer` or `automata-jung-visualizer` JAR at runtime. This allows for potentially more visualizers in the future.

* Replaced `System.out` logging, with calls to an SLF4j facade.
* Code improvements due to employment of several static code-analysis plugins (findbugs, checkstyle, PMD, etc.) as well as setting up continuous integration at [Travis CI](https://travis-ci.org/LearnLib/automatalib).

### Removed

* Several classes and methods annotated with `@Deprecated`.

### Fixed

* Several bugs detected either by our newly employed static code-analysis toolchain or by our ongoing efforts to write tests.


## [0.6.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.6.0) - 2015-06-03

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.5.2...automatalib-0.6.0)


## [0.5.2](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.5.2) - 2015-04-26

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.5.1...automatalib-0.5.2)


## [0.5.1](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.5.1) - 2015-01-15

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.5.0...automatalib-0.5.1)


## [0.5.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.5.0) - 2015-01-13

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.4.1...automatalib-0.5.0)


## [0.4.1](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.4.1) - 2014-06-06

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.4.0...automatalib-0.4.1)


## [0.4.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.4.0) - 2014-04-11

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.3.1...automatalib-0.4.0)


## [0.3.1-ase2013-tutorial-r1](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.3.1-ase2013-tutorial-r1) - 2013-12-13


## [0.3.1](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.3.1) - 2013-11-06

[Full changelog](https://github.com/LearnLib/automatalib/compare/automatalib-0.3.0...automatalib-0.3.1)


## [0.3.1-ase2013-tutorial](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.3.1-ase2013-tutorial) - 2013-11-06


## [0.3.0](https://github.com/LearnLib/automatalib/releases/tag/automatalib-0.3.0) - 2013-06-14

[Full changelog](https://github.com/LearnLib/automatalib/compare/942077e113e2dd879a0a92b3cad91b14e67b1311...automatalib-0.3.0)
