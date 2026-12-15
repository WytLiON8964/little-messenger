package com.littlebits.messenger;
import org.signal.libsignal.protocol.IdentityKeyPair;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.io.FileNotFoundException;
public final class ProtocolIdentity {
 private final IdentityKeyPair pair;
 private final int registrationId;
 private ProtocolIdentity(IdentityKeyPair pair,int registrationId){this.pair=pair;this.registrationId=registrationId;}
 public IdentityKeyPair identityKeyPair(){return pair;}
 public int registrationId(){return registrationId;}
 // Call from a single account owner; not a complete protocol store.
 public static synchronized ProtocolIdentity open(SessionVault vault) throws Exception {
  byte[] data;
  try {data=vault.load();} catch(FileNotFoundException missing){
   IdentityKeyPair pair=IdentityKeyPair.generate();
   int id=1+new SecureRandom().nextInt(16380);
   byte[] encoded=pair.serialize();
   vault.save(ByteBuffer.allocate(4+encoded.length).putInt(id).put(encoded).array());
   return new ProtocolIdentity(pair,id);
  }
  if(data.length<=4) throw new java.security.GeneralSecurityException("Invalid identity snapshot");
  ByteBuffer buffer=ByteBuffer.wrap(data);int id=buffer.getInt();
  if(id<1 || id>16380) throw new java.security.GeneralSecurityException("Invalid registration ID");
  byte[] encoded=new byte[buffer.remaining()];buffer.get(encoded);
  return new ProtocolIdentity(new IdentityKeyPair(encoded),id);
 }
}
