package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V>
{
    private final Map<K, V> dictionary = new HashMap<>();

    @Override
    public synchronized void put(K key, V value)
    {
        dictionary.put(key, value);
    }

    @Override
    public synchronized V lookup(K key) throws ADTException
    {
        if (!dictionary.containsKey(key))
        {
            throw new ADTException(key + " is not defined.");
        }
        return dictionary.get(key);
    }

    @Override
    public synchronized boolean isDefined(K key)
    {
        return dictionary.containsKey(key);
    }

    @Override
    public synchronized void update(K key, V value) throws ADTException
    {
        if (!dictionary.containsKey(key))
        {
            throw new ADTException(key + " is not defined.");
        }
        dictionary.put(key, value);
    }

    @Override
    public synchronized void remove(K key) throws ADTException
    {
        if (!dictionary.containsKey(key))
        {
            throw new ADTException(key + " is not defined.");
        }
        dictionary.remove(key);
    }

    @Override
    public synchronized Map<K, V> getContent()
    {
        return dictionary;
    }

    @Override
    public synchronized Map<K, V> toMap()
    {
        return Map.copyOf(dictionary);
    }

    @Override
    public synchronized String toString()
    {
        return dictionary.toString();
    }

    public synchronized IDictionary<K, V> copy()
    {
        MyDictionary<K, V> clone = new MyDictionary<>();
        clone.dictionary.putAll(this.dictionary);
        return clone;
    }
}