package com.littlebits.messenger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.signal.libsignal.protocol.IdentityKeyPair;
public class ProtocolSmokeTest {
 @Test public void nativeIdentityRoundTrip() throws Exception {
  IdentityKeyPair pair=IdentityKeyPair.generate();
  byte[] encoded=pair.serialize();
  assertArrayEquals(encoded,new IdentityKeyPair(encoded).serialize());
  assertFalse(java.util.Arrays.equals(encoded,IdentityKeyPair.generate().serialize()));
 }
}
