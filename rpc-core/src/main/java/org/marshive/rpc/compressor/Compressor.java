package org.marshive.rpc.compressor;

/**
 * @author Qhbee
 **/
public interface Compressor {
    byte[] compress(byte[] data);

    byte[] decompress(byte[] data);
}
