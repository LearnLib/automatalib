/* Copyright (C) 2013-2026 TU Dortmund University
 * This file is part of AutomataLib <https://automatalib.net>.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package net.automatalib.automaton.vpa.impl;

import java.util.Collections;
import java.util.HashSet;

import net.automatalib.alphabet.Alphabet;
import net.automatalib.alphabet.VPAlphabet;
import net.automatalib.alphabet.impl.Alphabets;
import net.automatalib.alphabet.impl.DefaultVPAlphabet;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.automaton.vpa.SEVPA;
import net.automatalib.automaton.vpa.SEVPAGraphView.SevpaViewEdge;
import net.automatalib.graph.Graph;
import net.automatalib.word.Word;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DefaultVPATest {

    /**
     * Tests the language of correctly matched brace-words, which can be described by the EBNF
     * {@code S -> ( S ) | [ S ] | () | []}.
     */
    @Test
    public void testBracketLanguageOneSevpa() {

        final Alphabet<Character> callAlphabet = Alphabets.fromArray('(', '[');
        final Alphabet<Character> returnAlphabet = Alphabets.fromArray(')', ']');
        final VPAlphabet<Character> alphabet =
                new DefaultVPAlphabet<>(Collections.emptyList(), callAlphabet, returnAlphabet);

        final DefaultOneSEVPA<Character> vpa = new DefaultOneSEVPA<>(alphabet);

        final Location init = vpa.addInitialState(false);
        final Location accepting = vpa.addState(true);

        vpa.setReturnSuccessor(init, ')', vpa.encodeStackSym(init, callAlphabet.getSymbolIndex('(')), accepting);
        vpa.setReturnSuccessor(init, ']', vpa.encodeStackSym(init, callAlphabet.getSymbolIndex('[')), accepting);
        vpa.setReturnSuccessor(accepting, ')', vpa.encodeStackSym(init, callAlphabet.getSymbolIndex('(')), accepting);
        vpa.setReturnSuccessor(accepting, ']', vpa.encodeStackSym(init, callAlphabet.getSymbolIndex('[')), accepting);

        checkBracketWord(vpa);
    }

    /**
     * Tests the language of correctly matched brace-words, which can be described by the EBNF
     * {@code S -> ( S ) | [ S ] | () | []}.
     */
    @Test
    public void testBracketLanguageNSevpa() {

        final Alphabet<Character> callAlphabet = Alphabets.fromArray('(', '[');
        final Alphabet<Character> returnAlphabet = Alphabets.fromArray(')', ']');
        final VPAlphabet<Character> alphabet =
                new DefaultVPAlphabet<>(Collections.emptyList(), callAlphabet, returnAlphabet);

        final DefaultNSEVPA<Character> vpa = new DefaultNSEVPA<>(alphabet);

        final Location init = vpa.addInitialState(false);
        final Location m1 = vpa.addModuleEntryLocation('(', false);
        final Location m2 = vpa.addModuleEntryLocation('[', false);
        final Location accepting = vpa.addState(true);

        vpa.setReturnSuccessor(m1, ')', vpa.encodeStackSym(init, (Character) '('), accepting);
        vpa.setReturnSuccessor(m2, ']', vpa.encodeStackSym(init, (Character) '['), accepting);

        vpa.setReturnSuccessor(m1, ')', vpa.encodeStackSym(init, (Character) '('), accepting);
        vpa.setReturnSuccessor(m1, ')', vpa.encodeStackSym(m1, (Character) '('), m1);
        vpa.setReturnSuccessor(m1, ')', vpa.encodeStackSym(m2, (Character) '('), m2);
        vpa.setReturnSuccessor(m2, ']', vpa.encodeStackSym(init, (Character) '['), accepting);
        vpa.setReturnSuccessor(m2, ']', vpa.encodeStackSym(m2, (Character) '['), m2);
        vpa.setReturnSuccessor(m2, ']', vpa.encodeStackSym(m1, (Character) '['), m1);

        checkBracketWord(vpa);

        Assert.assertThrows(IllegalArgumentException.class, () -> vpa.setInternalSuccessor(m1, null, m2));
        Assert.assertThrows(IllegalArgumentException.class,
                            () -> vpa.setReturnSuccessor(m1, ')', vpa.encodeStackSym(init, (Character) '('), m1));
        Assert.assertThrows(IllegalArgumentException.class,
                            () -> vpa.setReturnSuccessor(m2, ']', vpa.encodeStackSym(init, (Character) '['), m2));
    }

    private void checkBracketWord(SEVPA<?, Character> sevpa) {
        Assert.assertTrue(sevpa.getSemantics().accepts(Word.fromString("()")));
        Assert.assertTrue(sevpa.getSemantics().accepts(Word.fromString("[]")));
        Assert.assertTrue(sevpa.getSemantics().accepts(Word.fromString("(([[]]))")));
        Assert.assertTrue(sevpa.getSemantics().accepts(Word.fromString("([([])])")));
        Assert.assertTrue(sevpa.getSemantics().accepts(Word.fromString("[(())]")));

        Assert.assertFalse(sevpa.getSemantics().accepts(Word.fromString("")));
        Assert.assertFalse(sevpa.getSemantics().accepts(Word.fromString("([([")));
        Assert.assertFalse(sevpa.getSemantics().accepts(Word.fromString("(((]]]")));
        Assert.assertFalse(sevpa.getSemantics().accepts(Word.fromString(")(")));
        Assert.assertFalse(sevpa.getSemantics().accepts(Word.fromString("()()")));
    }

    /**
     * Test case for reported issue <a href="https://github.com/LearnLib/automatalib/pull/39">#39</a>.
     */
    @Test
    public void testGraphRepresentation() {

        final Alphabet<Integer> callAlphabet = Alphabets.integers(1, 10);
        final Alphabet<Integer> internalAlphabet = Alphabets.integers(11, 20);
        final Alphabet<Integer> returnAlphabet = Alphabets.integers(21, 30);
        final VPAlphabet<Integer> alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        // create arbitrary VPA
        final DefaultOneSEVPA<Integer> vpa = new DefaultOneSEVPA<>(alphabet);
        final Location init = vpa.addInitialState(false);
        final Location accepting = vpa.addState(true);

        // criss-cross internal successors
        for (Integer i : internalAlphabet) {
            final Location initSucc;
            final Location accSucc;

            if (i % 2 == 0) {
                initSucc = init;
                accSucc = accepting;
            } else {
                initSucc = accepting;
                accSucc = initSucc;
            }

            vpa.setInternalSuccessor(init, i, initSucc);
            vpa.setInternalSuccessor(accepting, i, accSucc);
        }

        // criss-cross return successors
        for (Integer r : returnAlphabet) {

            for (int i = 0; i < callAlphabet.size(); i++) {

                final Location initSucc;
                final Location accSucc;

                final int initSym = vpa.encodeStackSym(init, i);
                final int accSym = vpa.encodeStackSym(accepting, i);

                if (i % 2 == 0) {
                    initSucc = init;
                    accSucc = accepting;
                } else {
                    initSucc = accepting;
                    accSucc = initSucc;
                }

                vpa.setReturnSuccessor(init, r, initSym, initSucc);
                vpa.setReturnSuccessor(init, r, accSym, accSucc);
                vpa.setReturnSuccessor(accepting, r, initSym, accSucc);
                vpa.setReturnSuccessor(accepting, r, accSym, initSucc);
            }
        }

        verifyGraphRepresentation(alphabet, vpa, vpa.graphView());
    }

    private static <L, I> void verifyGraphRepresentation(VPAlphabet<I> alphabet,
                                                         OneSEVPA<L, I> vpa,
                                                         Graph<L, SevpaViewEdge<L, I>> graph) {

        Assert.assertEquals(new HashSet<>(vpa.getStates()), new HashSet<>(graph.getNodes()));

        for (L loc : vpa.getStates()) {
            for (SevpaViewEdge<L, I> edge : graph.getOutgoingEdges(loc)) {

                final I input = edge.input;
                final L target = edge.target;
                final L callLoc = edge.callLoc;
                final I callSymbol = edge.callSymbol;

                switch (alphabet.getSymbolType(input)) {
                    case CALL:
                        Assert.assertEquals(vpa.getModuleEntry(input), target);
                        break;
                    case INTERNAL:
                        Assert.assertEquals(vpa.getInternalSuccessor(loc, input), target);
                        break;
                    case RETURN:
                        Assert.assertNotNull(callLoc);
                        Assert.assertNotNull(callSymbol);
                        final int stackSym = vpa.encodeStackSym(callLoc, callSymbol);
                        Assert.assertEquals(vpa.getReturnSuccessor(loc, input, stackSym), target);
                        break;
                    default:
                        throw new IllegalStateException("Unknown symbol type: " + alphabet.getSymbolType(input));
                }
            }
        }
    }

    @Test
    public void testCreators() {
        final var internalAlphabet = Alphabets.characters('a', 'c');
        final var callAlphabet = Alphabets.characters('A', 'C');
        final var returnAlphabet = Alphabets.characters('X', 'Z');
        final var alphabet = new DefaultVPAlphabet<>(internalAlphabet, callAlphabet, returnAlphabet);

        final var creator = new DefaultOneSEVPA.Creator<Character>();

        Assert.assertThrows(IllegalArgumentException.class, () -> creator.createAutomaton(internalAlphabet));
        Assert.assertThrows(IllegalArgumentException.class, () -> creator.createAutomaton(internalAlphabet, 10));

        final var vpa = creator.createAutomaton(alphabet);

        // check that the instance is actually usable
        final var init = vpa.addInitialState(true);
        vpa.setAccepting(init, false);
        Assert.assertFalse(vpa.getStateProperty(init));
    }
}
