package infosecadventures.allsafe.challenges;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.util.Base64;

import androidx.fragment.app.Fragment;
import androidx.annotation.RequiresApi;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import infosecadventures.allsafe.R;
import infosecadventures.allsafe.utils.SnackUtil;

public class WeakCryptography extends Fragment {

    // CORRECTION 1 : Suppression de la clé en dur (KEY).
    // En PQC, cette clé AES serait générée localement et chiffrée via ML-KEM (Kyber) pour l'échange.

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 16;

    // CORRECTION 2 : Remplacement du mode ECB par AES-GCM (plus sécurisé et authentifié)
    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    public static String encrypt(String value, SecretKey secretKey) {
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            SecureRandom random = new SecureRandom();
            random.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH * 8, iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec);

            byte[] encrypted = cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));

            // On concatène l'IV et le texte chiffré pour pouvoir déchiffrer plus tard
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

            return Base64.encodeToString(combined, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // CORRECTION 3 : Remplacement de MD5 par SHA-256 (résistant aux collisions et au quantique)
    public static String sha256Hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            Log.e("ALLSAFE", "Erreur de hachage", e);
        }
        return "";
    }

    // CORRECTION 4 : Remplacement de Random() par SecureRandom() (imprévisible)
    public static String randomNumber() {
        SecureRandom secureRandom = new SecureRandom();
        int n = secureRandom.nextInt(100000) + 1;
        return Integer.toString(n);
    }

    @RequiresApi(api = Build.VERSION_CODES.KITKAT)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_weak_cryptography, container, false);
        final EditText secret = view.findViewById(R.id.secret);

        view.findViewById(R.id.encrypt).setOnClickListener(v -> {
            String plain_text = secret.getText().toString();
            if (!plain_text.isEmpty()) {
                try {
                    // Génération d'une clé AES sécurisée (256 bits)
                    KeyGenerator keyGen = KeyGenerator.getInstance("AES");
                    keyGen.init(256);
                    SecretKey secretKey = keyGen.generateKey();

                    // NOTE PQC : Dans une vraie application, cette clé AES serait chiffrée
                    // avec la clé publique Kyber (ML-KEM) avant d'être envoyée sur le réseau.

                    String result = encrypt(plain_text, secretKey);
                    SnackUtil.INSTANCE.simpleMessage(requireActivity(), "Result: " + result);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                SnackUtil.INSTANCE.simpleMessage(requireActivity(), "First, you have to enter your secrets!");
            }
        });

        view.findViewById(R.id.hash).setOnClickListener(v -> {
            String plain_text = secret.getText().toString();
            if (!plain_text.isEmpty()) {
                // Utilisation de la nouvelle fonction SHA-256
                SnackUtil.INSTANCE.simpleMessage(requireActivity(), "SHA-256 Hash: " + sha256Hash(plain_text));
            } else {
                SnackUtil.INSTANCE.simpleMessage(requireActivity(), "First, you have to enter your secrets!");
            }
        });

        view.findViewById(R.id.random).setOnClickListener(v -> SnackUtil.INSTANCE.simpleMessage(requireActivity(), "Secure Random: " + randomNumber()));
        return view;
    }
}