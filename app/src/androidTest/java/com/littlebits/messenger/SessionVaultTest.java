package com.littlebits.messenger;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
public class SessionVaultTest {
 @Test public void persistsAcrossInstances() throws Exception {
  android.content.Context c=InstrumentationRegistry.getInstrumentation().getTargetContext();
  String scope=java.util.UUID.randomUUID().toString();
  byte[] data={1,2,3,4};
  new SessionVault(c,scope).save(data);
  assertArrayEquals(data,new SessionVault(c,scope).load());
 }
}
