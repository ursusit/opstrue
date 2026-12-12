/*
 * Copyright (c) OpsTrue contributors.
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.opstrue.core.util;

import io.github.opstrue.core.id.IdGenerator;
import io.github.opstrue.core.id.UuidGenerator;
import io.github.opstrue.core.regexp.Regexp;
import io.github.opstrue.core.regexp.Regexps;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class TextAndIdContractTest {

    @Test
    public void placeholderAndIndexTemplatesSubstituteInOrder() {
        assertEquals("a1b2", StringTemplates.formatWithPlaceholder("a{}b{}", 1, 2));
        assertEquals("x-y", StringTemplates.formatWithIndex("{0}-{1}", "x", "y"));
        assertEquals("y-x", StringTemplates.formatWithIndex("{1}-{0}", "x", "y"));
    }

    @Test
    public void fluenterChainsFormatters() {
        assertEquals("a1b2", StringTemplates.fluenter("a{}b{}").formatWithPlaceHolder(1, 2).get());
        assertEquals("x-y", StringTemplates.fluenter("{0}-{1}").formatWithIndex("x", "y").get());
        assertEquals("Z", StringTemplates.fluenter("z").format(new StringTemplateFormatter() {
            @Override
            public String format(String template, Object... args) {
                return template.toUpperCase();
            }
        }).get());
    }

    @Test
    public void regexpMatchersCoverMatchFindAndSplit() {
        assertTrue(Regexps.match("ab+c", "abbbc"));
        assertFalse(Regexps.match("ab+c", "ac"));

        Regexp compiled = Regexps.compile("(\\w+)@(\\w+)");
        assertEquals("(\\w+)@(\\w+)", compiled.getPattern());
        assertTrue(Regexps.contains("host@realm", compiled));
        assertTrue(compiled.matcher("host@realm").find());
        assertEquals(3, Regexps.compile("-").split("a-b-c").length);
        assertEquals(1, compiled.split("a-b-c").length);
    }

    @Test
    public void uuidGeneratorEmitsCanonicalLowercaseForm() {
        IdGenerator<Object> generator = UuidGenerator.INSTANCE;
        Set<String> seen = new HashSet<String>();
        for (int i = 0; i < 2000; i++) {
            String id = generator.get();
            assertEquals(36, id.length());
            assertTrue("unexpected uuid form: " + id, id.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"));
            assertTrue("duplicate id: " + id, seen.add(id));
        }
        assertEquals(36, generator.get(new Object()).length());
        assertSame(UuidGenerator.INSTANCE, generator);
    }
}
