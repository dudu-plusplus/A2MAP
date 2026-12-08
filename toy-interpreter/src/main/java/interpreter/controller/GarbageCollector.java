package interpreter.controller;

import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class GarbageCollector
{
    private GarbageCollector()
    {
    }

    public static Set<Integer> getAddrFromSymTable(Collection<IValue> symTableValues)
    {
        return symTableValues.stream()
                .filter(v -> v instanceof RefValue)
                .map(v -> ((RefValue) v).address())
                .collect(Collectors.toSet());
    }

    public static Map<Integer, IValue> unsafeGarbageCollector(
            Set<Integer> symTableAddr,
            Map<Integer, IValue> heap
    )
    {
        return heap.entrySet().stream()
                .filter(e -> symTableAddr.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public static Map<Integer, IValue> safeGarbageCollector(
            Set<Integer> symTableAddr,
            Map<Integer, IValue> heap
    )
    {
        Set<Integer> reachable = new HashSet<>(symTableAddr);
        boolean changed;
        do
        {
            changed = false;
            Set<Integer> snapshot = new HashSet<>(reachable);
            for (Integer addr : snapshot)
            {
                IValue val = heap.get(addr);
                if (val instanceof RefValue refVal)
                {
                    if (reachable.add(refVal.address()))
                    {
                        changed = true;
                    }
                }
            }
        }
        while (changed);

        return heap.entrySet().stream()
                .filter(e -> reachable.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}