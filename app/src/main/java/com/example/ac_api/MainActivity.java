package com.example.ac_api;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    int idSeleccionado = -1;
    EditText txtProducto, txtPrecio, txtCategoria, txtUnidad;
    Button btnGuardar;
    ListView lvProductos;
    ArrayList<Producto> listaProductos = new ArrayList<>();
    String apiUrl = "http://demoapi.somee.com/api/productos";

    ExecutorService executor = Executors.newSingleThreadExecutor();
    Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        btnGuardar = findViewById(R.id.btnGuardarProducto);
        txtProducto = findViewById(R.id.edtProducto);
        txtPrecio = findViewById(R.id.edtPrecio);
        txtUnidad = findViewById(R.id.edtUnidadMedida);
        txtCategoria = findViewById(R.id.edtCategoria);
        lvProductos = findViewById(R.id.lvProductos);

        cargarProductos();

        btnGuardar.setOnClickListener(v -> {
            if (idSeleccionado == -1) {
                agregarProducto();
            } else {
                editarProductoFinal();
            }
        });
    }

    public void seleccionarParaEditar(Producto p) {
        idSeleccionado = p.getIdProducto();
        txtProducto.setText(p.getProducto1());
        txtPrecio.setText(String.valueOf(p.getPrecio()));
        txtUnidad.setText(p.getUnidadMedida());
        txtCategoria.setText(p.getCategoria());

        btnGuardar.setText("Actualizar");
        Toast.makeText(this, "Editando: " + p.getProducto1(), Toast.LENGTH_SHORT).show();
    }

    public void eliminarProducto(int id) {
        executor.execute(() -> {
            try {
                URL url = new URL(apiUrl + "/" + id);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("DELETE");

                int respuesta = con.getResponseCode();

                handler.post(() -> {
                    if (respuesta == HttpURLConnection.HTTP_OK || respuesta == HttpURLConnection.HTTP_NO_CONTENT) {
                        Toast.makeText(MainActivity.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                        cargarProductos();
                    } else {
                        Toast.makeText(MainActivity.this, "Error al eliminar: " + respuesta, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                handler.post(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        });
    }

    private void editarProductoFinal() {
        String prod = txtProducto.getText().toString();
        String precioStr = txtPrecio.getText().toString();
        String unidad = txtUnidad.getText().toString();
        String cat = txtCategoria.getText().toString();

        executor.execute(() -> {
            try {
                URL url = new URL(apiUrl + "/" + idSeleccionado);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("PUT");
                con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                con.setDoOutput(true);

                JSONObject nuevo = new JSONObject();
                nuevo.put("idProducto", idSeleccionado);
                nuevo.put("idEmpresa", 1);
                nuevo.put("producto1", prod);
                nuevo.put("precio", Double.parseDouble(precioStr));
                nuevo.put("unidadMedida", unidad);
                nuevo.put("categoria", cat);

                con.getOutputStream().write(nuevo.toString().getBytes());

                int respuesta = con.getResponseCode();

                handler.post(() -> {
                    if (respuesta == HttpURLConnection.HTTP_OK || respuesta == HttpURLConnection.HTTP_NO_CONTENT) {
                        Toast.makeText(MainActivity.this, "Producto editado", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                        cargarProductos();
                    } else {
                        Toast.makeText(MainActivity.this, "Error al editar: " + respuesta, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                handler.post(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        });
    }

    private void cargarProductos() {
        executor.execute(() -> {
            try {
                URL url = new URL(apiUrl);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                StringBuilder respuesta = new StringBuilder();
                String linea;

                while ((linea = reader.readLine()) != null) {
                    respuesta.append(linea);
                }

                JSONArray array = new JSONArray(respuesta.toString());
                ArrayList<Producto> tempLista = new ArrayList<>();

                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    Producto p = new Producto();
                    p.setIdProducto(obj.optInt("idProducto", 0));
                    p.setProducto1(obj.optString("producto1", "Sin nombre"));
                    p.setPrecio(obj.optDouble("precio", 0.0));
                    p.setCategoria(obj.optString("categoria", "ND"));
                    p.setUnidadMedida(obj.optString("unidadMedida", "ND"));
                    tempLista.add(p);
                }

                handler.post(() -> {
                    listaProductos.clear();
                    listaProductos.addAll(tempLista);
                    ProductoAdapter adapter = new ProductoAdapter(MainActivity.this, listaProductos);
                    lvProductos.setAdapter(adapter);
                });

            } catch (Exception e) {
                handler.post(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        });
    }

    private void agregarProducto() {
        String prod = txtProducto.getText().toString();
        String precioStr = txtPrecio.getText().toString();
        String unidad = txtUnidad.getText().toString();
        String cat = txtCategoria.getText().toString();

        executor.execute(() -> {
            try {
                URL url = new URL(apiUrl);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                con.setDoOutput(true);

                JSONObject nuevo = new JSONObject();
                nuevo.put("idEmpresa", 1);
                nuevo.put("producto1", prod);
                nuevo.put("precio", Double.parseDouble(precioStr));
                nuevo.put("unidadMedida", unidad);
                nuevo.put("categoria", cat);

                con.getOutputStream().write(nuevo.toString().getBytes());
                int respuesta = con.getResponseCode();

                handler.post(() -> {
                    if (respuesta == HttpURLConnection.HTTP_OK || respuesta == HttpURLConnection.HTTP_CREATED) {
                        Toast.makeText(MainActivity.this, "Producto agregado", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                        cargarProductos();
                    } else {
                        Toast.makeText(MainActivity.this, "Error al agregar: " + respuesta, Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                handler.post(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        });
    }

    private void limpiarCampos() {
        txtProducto.setText("");
        txtPrecio.setText("");
        txtUnidad.setText("");
        txtCategoria.setText("");
        idSeleccionado = -1;
        btnGuardar.setText("Guardar Producto");
    }
}