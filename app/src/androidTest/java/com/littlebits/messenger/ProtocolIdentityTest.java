package com.littlebits.messenger;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
public class ProtocolIdentityTest {
 @Test public void identitySurvivesReload() throws Exception {
  android.content.Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
  String scope="identity-test-"+java.util.UUID.randomUUID();
  ProtocolIdentity a=ProtocolIdentity.open(new SessionVault(context,scope));
  ProtocolIdentity b=ProtocolIdentity.open(new SessionVault(context,scope));
  assertEquals(a.registrationId(),b.registrationId());
  assertArrayEquals(a.identityKeyPair().serialize(),b.identityKeyPair().serialize());
 }
}
