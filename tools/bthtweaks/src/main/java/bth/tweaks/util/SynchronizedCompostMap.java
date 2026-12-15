package bth.tweaks.util;

import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;

/**
 * Composter chance map whose reads and writes are synchronized. Many mods add compostables from
 * FMLCommonSetupEvent, which runs on parallel worker threads, and two writes at the same time can
 * corrupt the plain hash map (seen as an ArrayIndexOutOfBoundsException in rehash, crashing the
 * game at startup).
 */
public class SynchronizedCompostMap<K> extends Object2FloatOpenHashMap<K> {
    @Override public synchronized float put(K k, float v) { return super.put(k, v); }
    @Override public synchronized float getFloat(Object k) { return super.getFloat(k); }
    @Override public synchronized float getOrDefault(Object k, float d) { return super.getOrDefault(k, d); }
    @Override public synchronized boolean containsKey(Object k) { return super.containsKey(k); }
    @Override public synchronized float removeFloat(Object k) { return super.removeFloat(k); }
    @Override public synchronized float putIfAbsent(K k, float v) { return super.putIfAbsent(k, v); }
    @Override public synchronized float addTo(K k, float incr) { return super.addTo(k, incr); }
    @Override public synchronized void putAll(java.util.Map<? extends K, ? extends Float> m) { super.putAll(m); }
    @Override public synchronized void clear() { super.clear(); }
    @Override public synchronized int size() { return super.size(); }
}
