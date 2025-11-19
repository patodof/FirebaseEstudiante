package com.example.firebaseestudiante;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import org.checkerframework.checker.units.qual.A;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //llamamos a nuestra funcion para cargar los datos de firebase a nuestra lista
        CargarDatos();

        //boton enviar
        Button boton_enviar = findViewById(R.id.boton_enviar);
        boton_enviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //Recuperar valores de los inputs
                EditText input_rut = findViewById(R.id.input_rut);
                EditText input_nombre = findViewById(R.id.input_nombre);
                EditText input_apellidos = findViewById(R.id.input_apellidos);
                EditText input_edad = findViewById(R.id.input_edad);

                String rut = input_rut.getText().toString();
                String nombre = input_nombre.getText().toString();
                String apellidos = input_apellidos.getText().toString();
                String edad = input_edad.getText().toString();

                //Objeto a enviar a FireStore
                Map<String, Object> OBJETO_ESTUDIANTE = new HashMap<>();
                OBJETO_ESTUDIANTE.put("RUT", rut);
                OBJETO_ESTUDIANTE.put("NOMBRE", nombre);
                OBJETO_ESTUDIANTE.put("APELLIDOS", apellidos);
                OBJETO_ESTUDIANTE.put("EDAD", edad);

                //Enviar objeto estudiante a Firestore
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("estudiantes").document(rut).set(OBJETO_ESTUDIANTE).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful() )
                        {
                            //se completo correctamente el agregar
                            Toast.makeText(MainActivity.this, "Estudiante agregado correctamente", Toast.LENGTH_LONG);
                            CargarDatos();
                        }
                        else
                        {
                            //hubo un error al agregar
                        }
                    }
                });
            }
        });
    }

    public void CargarDatos()
    {
        //Declarar Base de Datos Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        //Cargar datos de los documentos estudiantes que encuentre en firestore
        db.collection("estudiantes").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful() )
                {
                    //cuando podemos retornar datos correctamente desde firestore

                    //Crear arraylist para nuestra lista de datos en el xml
                    ArrayList<String> datos_adapter = new ArrayList<>();

                    //iterar los resultados de firebase
                    for(QueryDocumentSnapshot document : task.getResult() )
                    {
                        //poblar lista de datos
                        String dato_actual = "RUT: "+document.getString("RUT")+" NOMBRE: "+document.getString("NOMBRE")+" "+document.getString("APELLIDOS")+" EDAD: "+document.getString("EDAD");
                        datos_adapter.add(dato_actual);
                    }

                    //cargar datos a listview
                    ArrayAdapter adapter_lista = new ArrayAdapter(MainActivity.this, android.R.layout.simple_list_item_1, datos_adapter );
                    ListView lista_datos = findViewById(R.id.listado_datos);
                    lista_datos.setAdapter(adapter_lista);
                }
                else{
                    //ERROR DE CONEXION
                }
            }
        });
    }









}