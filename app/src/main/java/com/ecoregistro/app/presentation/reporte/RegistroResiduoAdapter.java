package com.ecoregistro.app.presentation.reporte;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.ecoregistro.app.R;
import com.ecoregistro.app.data.local.dao.RegistroResiduoDao;
import com.ecoregistro.app.data.local.entity.RegistroResiduoEntity;

import java.util.List;

public class RegistroResiduoAdapter extends BaseAdapter {

    private final Context context;
    private final List<RegistroResiduoEntity> registros;
    private final LayoutInflater inflater;
    private final RegistroResiduoDao registroResiduoDao;

    public RegistroResiduoAdapter(Context context, List<RegistroResiduoEntity> registros) {
        this.context = context;
        this.registros = registros;
        this.inflater = LayoutInflater.from(context);
        this.registroResiduoDao = new RegistroResiduoDao(context);
    }

    @Override
    public int getCount() {
        return registros.size();
    }

    @Override
    public Object getItem(int position) {
        return registros.get(position);
    }

    @Override
    public long getItemId(int position) {
        return registros.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_registro_residuo, parent, false);
            holder = new ViewHolder();
            holder.ivFoto = convertView.findViewById(R.id.ivItemFoto);
            holder.tvLugar = convertView.findViewById(R.id.tvItemLugar);
            holder.tvFecha = convertView.findViewById(R.id.tvItemFecha);
            holder.tvPeso = convertView.findViewById(R.id.tvItemPeso);
            holder.tvTipos = convertView.findViewById(R.id.tvItemTipos);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        RegistroResiduoEntity registro = registros.get(position);

        holder.tvLugar.setText("Lugar: " + registro.getLugar());
        holder.tvFecha.setText("Fecha: " + registro.getFecha());
        holder.tvPeso.setText(String.format("Peso: %.2f kg", registro.getPesoTotalKg()));

        List<String> tipos = registroResiduoDao.obtenerTiposPorRegistro(registro.getId());
        holder.tvTipos.setText("Tipos: " + TextUtils.join(", ", tipos));

        try {
            if (!TextUtils.isEmpty(registro.getFotoUri())) {
                holder.ivFoto.setImageURI(Uri.parse(registro.getFotoUri()));
            } else {
                holder.ivFoto.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } catch (Exception e) {
            holder.ivFoto.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        return convertView;
    }

    private static class ViewHolder {
        ImageView ivFoto;
        TextView tvLugar;
        TextView tvFecha;
        TextView tvPeso;
        TextView tvTipos;
    }
}