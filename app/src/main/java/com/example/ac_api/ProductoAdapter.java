package com.example.ac_api;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.cardview.widget.CardView;

import java.util.List;

public class ProductoAdapter extends ArrayAdapter<Producto> {
    private Context context;

    public ProductoAdapter(Context context, List<Producto> productos) {
        super(context, 0, productos);
        this.context = context;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_producto, parent, false);
        }

        Producto producto = getItem(position);

        TextView txtProducto = convertView.findViewById(R.id.tvNombreProductoItem);
        TextView txtCategoria = convertView.findViewById(R.id.tvCategoriaItem);
        TextView txtPrecio = convertView.findViewById(R.id.tvPrecioItem);
        TextView txtUnidad = convertView.findViewById(R.id.tvUnidadMedida);

        CardView btnEditar = convertView.findViewById(R.id.btnEditarItem);
        CardView btnEliminar = convertView.findViewById(R.id.btnEliminarItem);

        txtProducto.setText(producto.getProducto1());
        txtCategoria.setText(producto.getCategoria());
        txtUnidad.setText(producto.getUnidadMedida());
        txtPrecio.setText(String.format("Bs. %.2f", producto.getPrecio()));

        btnEditar.setOnClickListener(v -> {
            if (context instanceof MainActivity) {
                ((MainActivity) context).seleccionarParaEditar(producto);
            }
        });

        btnEliminar.setOnClickListener(v -> {
            if (context instanceof MainActivity) {
                ((MainActivity) context).eliminarProducto(producto.getIdProducto());
            }
        });

        return convertView;
    }
}