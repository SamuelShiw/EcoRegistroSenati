package com.ecoregistro.app.data.remote.firebase;

import com.ecoregistro.app.data.local.entity.RegistroResiduoEntity;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseRegistroDataSource {

    private static final String COLLECTION_REGISTROS = "registros_residuos";

    private final FirebaseFirestore firestore;

    public FirebaseRegistroDataSource() {
        firestore = FirebaseFirestore.getInstance();
    }

    public interface SyncCallback {
        void onSuccess();
        void onError(Exception e);
    }

    public void subirRegistro(RegistroResiduoEntity registro,
                              String usuarioNombre,
                              String usuarioDni,
                              List<String> tiposResiduo,
                              SyncCallback callback) {

        String documentId = "registro_local_" + registro.getId();

        Map<String, Object> data = new HashMap<>();
        data.put("localId", registro.getId());
        data.put("usuarioId", registro.getUsuarioId());
        data.put("usuarioNombre", usuarioNombre);
        data.put("usuarioDni", usuarioDni);
        data.put("lugar", registro.getLugar());
        data.put("fecha", registro.getFecha());
        data.put("pesoTotalKg", registro.getPesoTotalKg());
        data.put("fotoUri", registro.getFotoUri());
        data.put("tiposResiduo", tiposResiduo);
        data.put("fechaCreacion", registro.getFechaCreacion());
        data.put("timestampSync", FieldValue.serverTimestamp());

        firestore.collection(COLLECTION_REGISTROS)
                .document(documentId)
                .set(data)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(callback::onError);
    }
}