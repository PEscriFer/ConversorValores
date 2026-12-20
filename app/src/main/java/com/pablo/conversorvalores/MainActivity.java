package com.pablo.conversorvalores;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

/**
 * Pantalla principal. Se encarga de la interfaz: leer lo que escribe el usuario,
 * responder a los botones y mostrar el resultado. Los cálculos los hace la clase Conversor.
 */
public class MainActivity extends AppCompatActivity
        implements View.OnClickListener, RadioGroup.OnCheckedChangeListener {

    // Nombre de la colección de preferencias y clave donde se guarda la conversión
    private static final String NOMBRE_PREFERENCIAS = "PreferenciasConversor";
    private static final String CLAVE_ULTIMA_CONVERSION = "ultima_conversion";
    // Clave para conservar el resultado si se gira la pantalla
    private static final String CLAVE_ESTADO_RESULTADO = "estado_resultado";

    // Objetos que se ligarán a los elementos gráficos
    private EditText etValor;
    private RadioGroup rgTipo;
    private ImageView ivTipo;
    private CheckBox cbInvertir;
    private TextView tvSentido;
    private Spinner spDecimales;
    private TextView tvResultado;
    private Button btnCalcular, btnBorrar, btnGuardar, btnMostrar;

    // Texto de la última conversión realizada (null si aún no se ha calculado nada)
    private String ultimaConversion = null;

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

        // Ligamos cada objeto con su elemento gráfico mediante su id
        etValor = findViewById(R.id.etValor);
        rgTipo = findViewById(R.id.rgTipo);
        ivTipo = findViewById(R.id.ivTipo);
        cbInvertir = findViewById(R.id.cbInvertir);
        tvSentido = findViewById(R.id.tvSentido);
        spDecimales = findViewById(R.id.spDecimales);
        tvResultado = findViewById(R.id.tvResultado);
        btnCalcular = findViewById(R.id.btnCalcular);
        btnBorrar = findViewById(R.id.btnBorrar);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnMostrar = findViewById(R.id.btnMostrar);

        // Asignamos los listeners: la propia actividad gestiona los eventos
        btnCalcular.setOnClickListener(this);
        btnBorrar.setOnClickListener(this);
        btnGuardar.setOnClickListener(this);
        btnMostrar.setOnClickListener(this);
        cbInvertir.setOnClickListener(this);
        rgTipo.setOnCheckedChangeListener(this);

        // Por defecto, el resultado se muestra con 2 decimales (posición 2 de la lista)
        spDecimales.setSelection(2);

        // Si venimos de un giro de pantalla, recuperamos el resultado anterior
        if (savedInstanceState != null) {
            ultimaConversion = savedInstanceState.getString(CLAVE_ESTADO_RESULTADO);
            if (ultimaConversion != null) {
                tvResultado.setText(ultimaConversion);
            }
        }

        actualizarSentido();
    }

    /**
     * Se llama antes de que la actividad se destruya (por ejemplo, al girar el móvil).
     * Guardamos el resultado para no perderlo.
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(CLAVE_ESTADO_RESULTADO, ultimaConversion);
    }

    /**
     * Evento de pulsación de los botones y del CheckBox.
     * Usamos if/else en lugar de switch porque en las versiones actuales de Android
     * los identificadores R.id ya no son constantes y no se pueden usar en un "case".
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnCalcular) {
            calcular();
        } else if (id == R.id.btnBorrar) {
            borrar();
        } else if (id == R.id.btnGuardar) {
            guardar();
        } else if (id == R.id.btnMostrar) {
            mostrar();
        } else if (id == R.id.cbInvertir) {
            actualizarSentido();
        }
    }

    /**
     * Evento del RadioGroup: se ejecuta cuando el usuario cambia el tipo de conversión.
     * checkedId es el id del RadioButton que se acaba de marcar.
     */
    @Override
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        if (checkedId == R.id.rbMoneda) {
            ivTipo.setImageResource(R.drawable.ic_moneda);
        } else if (checkedId == R.id.rbTiempo) {
            ivTipo.setImageResource(R.drawable.ic_tiempo);
        } else if (checkedId == R.id.rbVelocidad) {
            ivTipo.setImageResource(R.drawable.ic_velocidad);
        }
        actualizarSentido();
    }

    /** Devuelve el tipo de conversión según el RadioButton marcado. */
    private int obtenerTipo() {
        int marcado = rgTipo.getCheckedRadioButtonId();
        if (marcado == R.id.rbTiempo) {
            return Conversor.TIEMPO;
        } else if (marcado == R.id.rbVelocidad) {
            return Conversor.VELOCIDAD;
        }
        return Conversor.MONEDA;
    }

    /** Muestra debajo del CheckBox el sentido de la conversión (por ejemplo, "Euros → Dólares"). */
    private void actualizarSentido() {
        boolean invertir = cbInvertir.isChecked();
        switch (obtenerTipo()) {
            case Conversor.TIEMPO:
                tvSentido.setText(invertir ? R.string.sentido_tiempo_inv : R.string.sentido_tiempo);
                break;
            case Conversor.VELOCIDAD:
                tvSentido.setText(invertir ? R.string.sentido_velocidad_inv : R.string.sentido_velocidad);
                break;
            default:
                tvSentido.setText(invertir ? R.string.sentido_moneda_inv : R.string.sentido_moneda);
                break;
        }
    }

    /** Botón Calcular: valida el dato, hace la conversión y muestra el resultado. */
    private void calcular() {
        String texto = etValor.getText().toString().trim();

        // Error 1: el campo está vacío
        if (texto.isEmpty()) {
            mostrarError(getString(R.string.error_vacio));
            return;
        }

        // Error 2: no es un número (letras, símbolos, varias comas...)
        if (!Conversor.esNumeroValido(texto)) {
            mostrarError(getString(R.string.error_numero, texto));
            return;
        }

        double valor;
        try {
            // Java usa el punto como separador decimal, así que cambiamos la coma por un punto
            valor = Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            mostrarError(getString(R.string.error_numero, texto));
            return;
        }

        int tipo = obtenerTipo();
        boolean invertir = cbInvertir.isChecked();
        double resultado = Conversor.convertir(valor, tipo, invertir);

        // Unidades de origen y destino según el tipo y el sentido
        String unidadOrigen;
        String unidadDestino;
        switch (tipo) {
            case Conversor.TIEMPO:
                unidadOrigen = getString(R.string.unidad_horas);
                unidadDestino = getString(R.string.unidad_minutos);
                break;
            case Conversor.VELOCIDAD:
                unidadOrigen = getString(R.string.unidad_kmh);
                unidadDestino = getString(R.string.unidad_ms);
                break;
            default:
                unidadOrigen = getString(R.string.unidad_euros);
                unidadDestino = getString(R.string.unidad_dolares);
                break;
        }
        if (invertir) {
            String auxiliar = unidadOrigen;
            unidadOrigen = unidadDestino;
            unidadDestino = auxiliar;
        }

        // Número de decimales elegido en el Spinner (posición 0 → 0 decimales, etc.)
        int decimales = spDecimales.getSelectedItemPosition();
        Locale espanol = Locale.forLanguageTag("es-ES");
        String textoValor = String.format(espanol, "%." + decimales + "f", valor);
        String textoResultado = String.format(espanol, "%." + decimales + "f", resultado);

        ultimaConversion = getString(R.string.formato_resultado,
                textoValor, unidadOrigen, textoResultado, unidadDestino);
        tvResultado.setText(ultimaConversion);
    }

    /** Botón Borrar: limpia la caja de texto y el resultado. */
    private void borrar() {
        etValor.setText("");
        tvResultado.setText(R.string.resultado_inicial);
        ultimaConversion = null;
        etValor.requestFocus();
    }

    /** Botón Guardar: guarda la última conversión en las preferencias del teléfono. */
    private void guardar() {
        if (ultimaConversion == null) {
            mostrarError(getString(R.string.error_nada_guardar));
            return;
        }
        SharedPreferences prefs = getSharedPreferences(NOMBRE_PREFERENCIAS, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(CLAVE_ULTIMA_CONVERSION, ultimaConversion);
        editor.commit();
        Toast.makeText(this, R.string.msg_guardado, Toast.LENGTH_SHORT).show();
    }

    /** Botón Mostrar: recupera la conversión guardada y la muestra en un diálogo. */
    private void mostrar() {
        SharedPreferences prefs = getSharedPreferences(NOMBRE_PREFERENCIAS, Context.MODE_PRIVATE);
        // Si no existe la preferencia, devuelve el valor por defecto (null)
        String guardada = prefs.getString(CLAVE_ULTIMA_CONVERSION, null);

        new AlertDialog.Builder(this)
                .setTitle(R.string.titulo_guardada)
                .setIcon(R.drawable.ic_moneda)
                .setMessage(guardada != null ? guardada : getString(R.string.msg_sin_guardar))
                .setPositiveButton(R.string.boton_aceptar, null)
                .show();
    }

    /** Muestra un mensaje de error en una ventana de alerta. */
    private void mostrarError(String mensaje) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.titulo_error)
                .setMessage(mensaje)
                .setPositiveButton(R.string.boton_aceptar, null)
                .show();
    }
}
