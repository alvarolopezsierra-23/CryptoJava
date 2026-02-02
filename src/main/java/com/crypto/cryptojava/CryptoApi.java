package com.crypto.cryptojava;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import org.json.JSONArray;
import org.json.JSONObject;
import javax.swing.JOptionPane;

public class CryptoApi{
    
    public JSONArray ConexionAPI(){
        
        JSONArray data = null;
        
        try{
            URL url = new URL("https://api.coinlore.net/api/tickers/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null){
                response.append(line);
            }
            reader.close();

            JSONObject json = new JSONObject(response.toString());
            data = json.getJSONArray("data");
            
            
        } catch (Exception e){

            e.printStackTrace();
            
        }
        
        return data;
    }
    
    public void CryptoBuscador(JTextField buscador, JTextField nombre, JTextField posicion, JTextField valor){
        
        JSONArray data = ConexionAPI();
        
        String valorBuscado = buscador.getText().toUpperCase();
        JSONObject cryptoEncontrada = null;

        for (int i = 0; i < data.length(); i++){
            JSONObject crypto = data.getJSONObject(i);
            if ((crypto.getString("symbol").equalsIgnoreCase(valorBuscado))||(crypto.getString("name").equalsIgnoreCase(valorBuscado))){
                cryptoEncontrada = crypto;
                break;
            }
        }

        if (cryptoEncontrada == null){
            JOptionPane.showMessageDialog(null,
                    "Criptomoneda no encontrada",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String name = cryptoEncontrada.getString("name");
        String symbol = cryptoEncontrada.getString("symbol");
        int rank = cryptoEncontrada.getInt("rank");
        double priceUSD = cryptoEncontrada.getDouble("price_usd");
        double percent24h = cryptoEncontrada.getDouble("percent_change_24h");



        nombre.setText(name+"("+symbol+")");
        posicion.setText(String.valueOf(rank));
        valor.setText(String.valueOf(priceUSD)+"("+percent24h+")");
    }
    
    public void CryptoRanking(JTable tablaCrypto){
        
        DefaultTableModel modelo = new DefaultTableModel();
        String[] columnas = {"Top", "Nombre", "Precio USD", "Valor BTC"};
        modelo.setColumnIdentifiers(columnas);
        tablaCrypto.setModel(modelo);
        
        JSONArray data = ConexionAPI();
        
        JSONArray dataSorted = null;
        
        //ordenar en ranking
        for (int i = 0; i < 20; i++){
            JSONObject crypto = data.getJSONObject(i);
            modelo.addRow(new Object[]{crypto.getInt("rank"), crypto.getString("name"), crypto.getDouble("price_usd"), crypto.getDouble("price_btc")});
        }
        
    }
}
