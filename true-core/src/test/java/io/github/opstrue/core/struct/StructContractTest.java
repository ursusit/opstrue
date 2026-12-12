/*
 * Copyright (c) OpsTrue contributors.
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.opstrue.core.struct;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class StructContractTest {

    @Test
    public void pipelineFiltersMapsAndCounts() {
        Pipeline<Integer> source = Pipeline.of(Arrays.asList(1, 2, 3, 4, 5));
        assertEquals(5, source.count());

        List<String> mapped = new ArrayList<String>();
        Pipeline.of(Arrays.asList(1, 2, 3, 4)).filter(each -> each % 2 == 0)
                .map(each -> "n" + each)
                .forEach(mapped::add);
        assertEquals(Arrays.asList("n2", "n4"), mapped);

        assertEquals(2, Pipeline.of(Arrays.asList(1, 2, 3, 4)).filter(each -> each > 2).count());
        assertEquals(Integer.valueOf(3), Pipeline.of(Arrays.asList(null, 3)).clearNulls().findFirst());
        assertTrue(Pipeline.of(Arrays.asList("a", "b")).anyMatch(each -> "b".equals(each)));
        assertFalse(Pipeline.of(Arrays.asList("a", "b")).allMatch(each -> "a".equals(each)));
        assertTrue(Pipeline.of(Arrays.asList("a", "b")).noneMatch(each -> "z".equals(each)));
        assertEquals("b", Pipeline.of(Arrays.asList("a", "b")).findFirst(each -> "b".equals(each)));
        assertEquals(Arrays.asList("x", "y"), Pipeline.of("x", "y").asList());
    }

    @Test
    public void emptyPipelineHasNoFirstElement() {
        List<String> nothing = new ArrayList<String>();
        assertNull(Pipeline.of(nothing).findFirst());
        assertEquals(0, Pipeline.of(nothing).count());
        assertFalse(Pipeline.of(nothing).anyMatch(each -> true));
    }

    @Test
    public void holderCarriesAndResetsItsValue() {
        Holder<String> holder = new Holder<String>("first");
        assertEquals("first", holder.get());
        assertFalse(holder.isNull());
        holder.reset();
        assertTrue(holder.isNull());
        assertTrue(holder.isEmpty());
        holder.set("second");
        assertEquals("second", holder.get());
        assertSame(holder.get(), holder.get());
    }

    @Test
    public void multiKeyMapStoresByTwoKeys() {
        MultiKeyMap<String> map = new MultiKeyMap<String>();
        map.put("a", "1", "pair-a-1");
        map.put("a", "2", "pair-a-2");
        assertEquals("pair-a-1", map.get("a", "1"));
        assertEquals(2, map.size());
        assertTrue(map.containsKey("a", "2"));
        assertFalse(map.containsKey("b", "2"));
    }

    @Test
    public void multiKeyMapRejectsUnknownCompositeKey() {
        MultiKeyMap<String> map = new MultiKeyMap<String>();
        map.put("a", "1", "pair-a-1");
        assertFalse(map.containsKey("missing", "missing"));
    }
}
