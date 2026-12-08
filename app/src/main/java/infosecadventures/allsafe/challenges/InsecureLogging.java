package infosecadventures.allsafe.challenges;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

import infosecadventures.allsafe.BuildConfig; // IMPORTANT : Pour vérifier si on est en mode Debug
import infosecadventures.allsafe.R;

public class InsecureLogging extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_insecure_logging, container, false);
        setHasOptionsMenu(true);
        TextInputEditText secret = view.findViewById(R.id.secret);
        secret.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE && !Objects.requireNonNull(secret.getText()).toString().equals("")) {

                // CORRECTION : On n'affiche le log QUE si l'application est en mode développement (Debug).
                // En production (Release), la ligne est totalement ignorée.
                // Cela respecte la norme MASVS-STORAGE-3.
                if (BuildConfig.DEBUG) {
                    Log.d("ALLSAFE_DEBUG", "User entered secret (Debug mode only)");
                    // On ne log plus la valeur saisie "secret.getText().toString()" pour éviter toute fuite.
                }

            }
            return false;
        });
        return view;
    }
}