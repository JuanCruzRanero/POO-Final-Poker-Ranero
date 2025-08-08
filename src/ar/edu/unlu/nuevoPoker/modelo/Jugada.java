package ar.edu.unlu.nuevoPoker.modelo;

import java.util.*;

public class Jugada implements Comparable<Jugada>{
	
    private TipoJugada tipo;
    private List<Carta> cartasMano;
    private List<Integer> valoresOrdenados;
    private String descripcion;
    
    public Jugada(List<Carta> cartasMano){
        this.cartasMano = cartasMano;
        evaluar();
    }

    private void evaluar() {
        Map<ValorCarta, Integer> contador = new HashMap<>();
        Map<PaloCarta, Integer> palos = new HashMap<>();

        for (Carta carta : cartasMano) {
            contador.put(carta.getValor(), contador.getOrDefault(carta.getValor(), 0) + 1);
            palos.put(carta.getPalo(), palos.getOrDefault(carta.getPalo(), 0) + 1);
        }

        boolean esColor = palos.values().stream().anyMatch(v -> v == 5);
        List<Integer> valores = new ArrayList<>();
        for (Carta carta : cartasMano) valores.add(carta.getValor().ordinal());
        Collections.sort(valores);
        valoresOrdenados = new ArrayList<>(valores);
        Collections.reverse(valoresOrdenados);

        boolean esEscalera = esEscalera(valores);

        if(esColor && esEscaleraReal(cartasMano)) {
            tipo = TipoJugada.ESCALERA_REAL;
            descripcion = "Escalera real";
        } else if (esColor && esEscalera) {
            tipo = TipoJugada.ESCALERA_COLOR;
            descripcion = "Escalera de color";
        } else if (tieneNDeUnMismoValor(contador, 4)) {
            tipo = TipoJugada.POKER;
            descripcion = "Póker";
        } else if (tieneFull(contador)) {
            tipo = TipoJugada.FULL;
            descripcion = "Full";
        } else if (esColor) {
            tipo = TipoJugada.COLOR;
            descripcion = "Color";
        } else if (esEscalera) {
            tipo = TipoJugada.ESCALERA;
            descripcion = "Escalera";
        } else if (tieneNDeUnMismoValor(contador, 3)) {
            tipo = TipoJugada.TRIO;
            descripcion = "Trío";
        } else if (tieneDoblePar(contador)) {
            tipo = TipoJugada.DOBLE_PAR;
            descripcion = "Doble par";
        } else if (tieneNDeUnMismoValor(contador, 2)) {
            tipo = TipoJugada.PAR;
            descripcion = "Par";
        } else {
            tipo = TipoJugada.CARTA_ALTA;
            descripcion = "Carta alta";
        }

        valoresOrdenados = armarValoresOrdenados(contador);
    }

    private boolean esEscalera(List<Integer> valores) {
        Set<Integer> set = new HashSet<>(valores);
        if (set.size() != 5) return false;

        List<Integer> sorted = new ArrayList<>(set);
        Collections.sort(sorted);

        // As vs 2 3 4 5
        if (sorted.equals(Arrays.asList(0, 1, 2, 3, 12))) return true;

        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i) - sorted.get(i - 1) != 1) return false;
        }
        return true;
    }

    private boolean tieneNDeUnMismoValor(Map<ValorCarta, Integer> contador, int n) {
        return contador.values().stream().anyMatch(c -> c == n);
    }

    private boolean tieneFull(Map<ValorCarta, Integer> contador) {
        return contador.containsValue(3) && contador.containsValue(2);
    }

    private boolean tieneDoblePar(Map<ValorCarta, Integer> contador) {
        return contador.values().stream().filter(v -> v == 2).count() == 2;
    }

    private List<Integer> armarValoresOrdenados(Map<ValorCarta, Integer> contador) {
        List<Map.Entry<ValorCarta, Integer>> lista = new ArrayList<>(contador.entrySet());

        lista.sort((a, b) -> {
            if (!Objects.equals(b.getValue(), a.getValue())) {
                return Integer.compare(b.getValue(), a.getValue());
            } else {
                return Integer.compare(b.getKey().ordinal(), a.getKey().ordinal());
            }
        });

        List<Integer> resultado = new ArrayList<>();
        for (Map.Entry<ValorCarta, Integer> e : lista) {
            for (int i = 0; i < e.getValue(); i++) {
                resultado.add(e.getKey().ordinal());
            }
        }

        return resultado;
    }

    private boolean esEscaleraReal(List<Carta> cartas) {
        cartas.sort((a, b) -> b.getValor().ordinal() - a.getValor().ordinal());

        int[] ordinalesEsperados = {
                ValorCarta.A.ordinal(),
                ValorCarta.K.ordinal(),
                ValorCarta.Q.ordinal(),
                ValorCarta.J.ordinal(),
                ValorCarta.DIEZ.ordinal()
        };

        for (int i = 0; i < 5; i++) {
            if (cartas.get(i).getValor().ordinal() != ordinalesEsperados[i]) return false;
        }

        return true;
    }

    @Override
    public int compareTo(Jugada otra) {
        int cmp = Integer.compare(this.tipo.ordinal(), otra.tipo.ordinal());
        if (cmp != 0) return cmp;

        for (int i = 0; i < Math.min(this.valoresOrdenados.size(), otra.valoresOrdenados.size()); i++) {
            cmp = Integer.compare(this.valoresOrdenados.get(i), otra.valoresOrdenados.get(i));
            if (cmp != 0) return cmp;
        }
        return 0;
    }

    // GETTERS
    public TipoJugada getTipo() {return tipo;}
    public String getDescripcion() {return descripcion;}
}
