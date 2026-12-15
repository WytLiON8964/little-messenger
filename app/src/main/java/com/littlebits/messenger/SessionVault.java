package com.littlebits.messenger;
import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;
import java.io.*;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.charset.StandardCharsets;

/** Single-process encrypted snapshot primitive. Not a complete SignalProtocolStore. */
public final class SessionVault {
 private final AtomicFile file;
 private final String alias;
 private final byte[] aad;
 public SessionVault(Context context, String accountScope) throws Exception {
  if(accountScope == null || accountScope.isEmpty()) throw new IllegalArgumentException("Missing account scope");
  aad=accountScope.getBytes(StandardCharsets.UTF_8);
  byte[] hash=MessageDigest.getInstance("SHA-256").digest(aad);
  StringBuilder hex=new StringBuilder();
  for(byte v:hash) hex.append(String.format(java.util.Locale.ROOT,"%02x",v & 255));
  alias="little-messenger-v1-"+hex;
  file=new AtomicFile(new File(context.getNoBackupFilesDir(),alias+".vault"));
 }
 private SecretKey key(boolean create) throws Exception {
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore"); ks.load(null);
  if(ks.containsAlias(alias)) return (SecretKey)ks.getKey(alias,null);
  if(!create || file.getBaseFile().exists()) throw new GeneralSecurityException("Vault key missing");
  KeyGenerator kg=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
  kg.init(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build());
  return kg.generateKey();
 }
 public synchronized void save(byte[] snapshot) throws Exception {
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE,key(true)); c.updateAAD(aad);
  byte[] iv=c.getIV(), encrypted=c.doFinal(snapshot);
  if(iv.length!=12) throw new GeneralSecurityException("Unexpected nonce length");
  FileOutputStream out=file.startWrite();
  try {out.write(1);out.write(iv);out.write(encrypted);file.finishWrite(out);} catch(Exception e){file.failWrite(out);throw e;}
 }
 public synchronized byte[] load() throws Exception {
  byte[] data=file.readFully();
  if(data.length<29 || data[0]!=1) throw new GeneralSecurityException("Invalid vault");
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(false),new GCMParameterSpec(128,data,1,12));c.updateAAD(aad);
  return c.doFinal(data,13,data.length-13);
 }
}
