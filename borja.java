import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class Main {

    static class EquipoElectrico {
        private int id;
        private String nombre;
        private double potenciaWatts;
        private double horasUsoDiario;
        private String categoria;
        private double horasAutonomia;

        public EquipoElectrico(int id, String nombre, double potenciaWatts, double horasUsoDiario,
                              String categoria, double horasAutonomia) {
            this.id = id;
            this.nombre = nombre;
            this.potenciaWatts = potenciaWatts;
            this.horasUsoDiario = horasUsoDiario;
            this.categoria = categoria.toUpperCase();
            this.horasAutonomia = horasAutonomia;
        }

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public double getPotenciaWatts() { return potenciaWatts; }
        public double getHorasUsoDiario() { return horasUsoDiario; }
        public String getCategoria() { return categoria; }
        public double getHorasAutonomia() { return horasAutonomia; }

        public double calcularConsumoMensualKwh(int dias) {
            return (potenciaWatts * horasUsoDiario * dias) / 1000.0;
        }

        public double calcularCostoMensual(int dias, double tarifa) {
            return calcularConsumoMensualKwh(dias) * tarifa;
        }

        public int prioridadOrden() {
            switch (categoria) {
                case "CRITICO": return 1;
                case "ESENCIAL": return 2;
                default: return 3;
            }
        }

        @Override
        public String toString() {
            return String.format("[%d] %s | %.1fW | %.1fh/dia | %s | Autonomia: %.1fh",
                    id, nombre, potenciaWatts, horasUsoDiario, categoria, horasAutonomia);
        }
    }

    static class GestorEquipos {
        private List<EquipoElectrico> equipos = new ArrayList<>();
        private int siguienteId = 1;

        public String registrarEquipo(String nombre, double potencia, double horasDia,
                                      String categoria, double autonomia) {
            if (nombre == null || nombre.trim().isEmpty() || categoria == null || categoria.trim().isEmpty()) {
                return "ERROR: Faltan datos obligatorios (nombre o categoria vacios).";
            }
            if (potencia <= 0) {
                return "ERROR: La potencia debe ser mayor que cero (W > 0).";
            }
            if (horasDia < 0 || horasDia > 24 || autonomia < 0) {
                return "ERROR: Valores de horas invalidos.";
            }
            String catUpper = categoria.trim().toUpperCase();
            if (!catUpper.equals("CRITICO") && !catUpper.equals("ESENCIAL") && !catUpper.equals("PRESCINDIBLE")) {
                return "ERROR: Categoria invalida. Use CRITICO, ESENCIAL o PRESCINDIBLE.";
            }

            EquipoElectrico eq = new EquipoElectrico(siguienteId++, nombre.trim(), potencia, horasDia, catUpper, autonomia);
            equipos.add(eq);
            return "EXITO: Equipo registrado correctamente -> " + eq;
        }

        public List<EquipoElectrico> getEquipos() {
            return equipos;
        }

        public double calcularConsumoTotalMensual(int dias) {
            double total = 0;
            for (EquipoElectrico e : equipos) {
                total += e.calcularConsumoMensualKwh(dias);
            }
            return total;
        }

        public double calcularCostoTotalMensual(int dias, double tarifa) {
            double total = 0;
            for (EquipoElectrico e : equipos) {
                total += e.calcularCostoMensual(dias, tarifa);
            }
            return total;
        }

        public List<EquipoElectrico> rankingMayorConsumo(int dias) {
            List<EquipoElectrico> copia = new ArrayList<>(equipos);
            copia.sort((a, b) -> Double.compare(b.calcularConsumoMensualKwh(dias), a.calcularConsumoMensualKwh(dias)));
            return copia;
        }
    }

    static class CorteLuz {
        private int id;
        private String fecha;
        private double horaInicio;
        private double horaFin;
        private String tipo;
        private String sector;
        private String estado;

        public CorteLuz(int id, String fecha, double horaInicio, double horaFin, String tipo, String sector) {
            this.id = id;
            this.fecha = fecha;
            this.horaInicio = horaInicio;
            this.horaFin = horaFin;
            this.tipo = tipo.toUpperCase();
            this.sector = sector;
            this.estado = "PENDIENTE";
        }

        public int getId() { return id; }
        public String getFecha() { return fecha; }
        public double getHoraInicio() { return horaInicio; }
        public double getHoraFin() { return horaFin; }
        public String getTipo() { return tipo; }
        public String getSector() { return sector; }
        public String getEstado() { return estado; }

        public double calcularDuracionHoras() {
            return horaFin - horaInicio;
        }

        public void actualizarEstadoPorHoraActual(double horaActual) {
            if (horaActual < horaInicio) {
                this.estado = "PENDIENTE";
            } else if (horaActual >= horaInicio && horaActual <= horaFin) {
                this.estado = "EN CURSO";
            } else {
                this.estado = "FINALIZADO";
            }
        }

        @Override
        public String toString() {
            return String.format("Corte #%d | Fecha: %s | %.1fh - %.1fh (Duracion: %.1fh) | %s | Sector: %s | Estado: %s",
                    id, fecha, horaInicio, horaFin, calcularDuracionHoras(), tipo, sector, estado);
        }
    }

    static class GestorCortes {
        private List<CorteLuz> cortes = new ArrayList<>();
        private int siguienteId = 1;

        public String registrarCorte(String fecha, double horaInicio, double horaFin, String tipo, String sector) {
            if (fecha == null || fecha.trim().isEmpty() || tipo == null || tipo.trim().isEmpty() || sector == null || sector.trim().isEmpty()) {
                return "ERROR: Todos los campos del corte son obligatorios.";
            }
            if (horaFin <= horaInicio) {
                return "ERROR: La hora de fin (" + horaFin + ") debe ser mayor que la hora de inicio (" + horaInicio + ").";
            }
            String tipoUpper = tipo.trim().toUpperCase();
            if (!tipoUpper.equals("PROGRAMADO") && !tipoUpper.equals("IMPREVISTO")) {
                return "ERROR: Tipo de corte invalido. Use PROGRAMADO o IMPREVISTO.";
            }

            CorteLuz corte = new CorteLuz(siguienteId++, fecha.trim(), horaInicio, horaFin, tipoUpper, sector.trim());
            cortes.add(corte);
            return "EXITO: Corte registrado correctamente -> " + corte;
        }

        public CorteLuz buscarPorId(int id) {
            for (CorteLuz c : cortes) {
                if (c.getId() == id) return c;
            }
            return null;
        }

        public List<CorteLuz> getCortes() {
            return cortes;
        }

        public List<EquipoElectrico> obtenerEquiposEnRiesgo(CorteLuz corte, List<EquipoElectrico> equipos) {
            double duracion = corte.calcularDuracionHoras();
            List<EquipoElectrico> enRiesgo = new ArrayList<>();
            for (EquipoElectrico eq : equipos) {
                if (eq.getHorasAutonomia() <= duracion) {
                    enRiesgo.add(eq);
                }
            }
            return enRiesgo;
        }
    }

    static class MetaConsumo {
        private int mes;
        private int anio;
        private double metaKwh;

        public MetaConsumo(int mes, int anio, double metaKwh) {
            this.mes = mes;
            this.anio = anio;
            this.metaKwh = metaKwh;
        }

        public int getMes() { return mes; }
        public int getAnio() { return anio; }
        public double getMetaKwh() { return metaKwh; }

        public double calcularPorcentajeCumplimiento(double kwhConsumidos) {
            return (kwhConsumidos / metaKwh) * 100.0;
        }

        public String evaluarConsumo(double kwhConsumidos) {
            double pct = calcularPorcentajeCumplimiento(kwhConsumidos);
            if (pct < 70.0) return "NORMAL";
            if (pct <= 100.0) return "PRECAUCION";
            return "EXCEDIDO";
        }

        public String obtenerRecomendacion(double kwhConsumidos) {
            String nivel = evaluarConsumo(kwhConsumidos);
            switch (nivel) {
                case "NORMAL":
                    return "Consumo dentro del rango seguro (< 70%). Mantenga sus habitos actuales.";
                case "PRECAUCION":
                    return "Consumo entre 70% y 100%. Modere el uso de equipos de alto consumo y prepare respaldos.";
                default:
                    return "META EXCEDIDA (> 100%). Reduzca horas de uso de aparatos no criticos de inmediato.";
            }
        }
    }

    static class GestorMetas {
        private List<MetaConsumo> metas = new ArrayList<>();

        public MetaConsumo buscarMeta(int mes, int anio) {
            for (MetaConsumo m : metas) {
                if (m.getMes() == mes && m.getAnio() == anio) return m;
            }
            return null;
        }

        public String definirMeta(int mes, int anio, double metaKwh) {
            if (mes < 1 || mes > 12) {
                return "ERROR: Mes invalido (1-12).";
            }
            if (metaKwh <= 0) {
                return "ERROR: La meta de consumo en kWh debe ser positiva (> 0).";
            }
            if (buscarMeta(mes, anio) != null) {
                return String.format("ERROR: Ya existe una meta registrada para %02d/%d.", mes, anio);
            }
            MetaConsumo nueva = new MetaConsumo(mes, anio, metaKwh);
            metas.add(nueva);
            return String.format("EXITO: Meta definida para %02d/%d -> %.2f kWh.", mes, anio, metaKwh);
        }
    }

    static class PerdidaCorte {
        private int id;
        private int idCorte;
        private String descripcion;
        private double valorDolares;

        public PerdidaCorte(int id, int idCorte, String descripcion, double valorDolares) {
            this.id = id;
            this.idCorte = idCorte;
            this.descripcion = descripcion;
            this.valorDolares = valorDolares;
        }

        public int getId() { return id; }
        public int getIdCorte() { return idCorte; }
        public String getDescripcion() { return descripcion; }
        public double getValorDolares() { return valorDolares; }

        @Override
        public String toString() {
            return String.format("Perdida #%d | Corte #%d | %s | $%.2f USD", id, idCorte, descripcion, valorDolares);
        }
    }

    static class GestorContingenciaPerdidas {
        private List<PerdidaCorte> perdidas = new ArrayList<>();
        private int siguienteId = 1;

        public void generarPlanParaCorte(CorteLuz corte, List<EquipoElectrico> equipos) {
            double duracion = corte.calcularDuracionHoras();
            List<EquipoElectrico> ordenados = new ArrayList<>(equipos);
            ordenados.sort(Comparator.comparingInt(EquipoElectrico::prioridadOrden));

            System.out.println("=== PLAN DE CONTINGENCIA - CORTE #" + corte.getId() + " (" + corte.getSector() + ") ===");
            System.out.println("Duracion del corte: " + duracion + " horas");
            for (EquipoElectrico eq : ordenados) {
                boolean enRiesgo = eq.getHorasAutonomia() <= duracion;
                String accion;
                if (eq.getCategoria().equals("CRITICO")) {
                    accion = enRiesgo ? "Mantener cerrado/con respaldo urgente; riesgo de deterioro" : "Priorizar respaldo y evitar abrir puertas";
                } else if (eq.getCategoria().equals("ESENCIAL")) {
                    accion = enRiesgo ? "Cargar dispositivos antes del corte y limitar uso" : "Usar solo lo necesario durante el corte";
                } else {
                    accion = "Desconectar antes del corte para ahorrar energia y evitar picos";
                }
                System.out.printf("- [%s] %s (Autonomia: %.1fh) | Riesgo: %s | Accion: %s%n",
                        eq.getCategoria(), eq.getNombre(), eq.getHorasAutonomia(),
                        enRiesgo ? "SI" : "NO", accion);
            }
        }

        public String registrarPerdida(int idCorte, String descripcion, double valorDolares) {
            if (descripcion == null || descripcion.trim().isEmpty()) {
                return "ERROR: La descripcion de la perdida es obligatoria.";
            }
            if (valorDolares <= 0) {
                return "ERROR: El valor en dolares debe ser mayor que cero.";
            }
            PerdidaCorte p = new PerdidaCorte(siguienteId++, idCorte, descripcion.trim(), valorDolares);
            perdidas.add(p);
            return "EXITO: Perdida registrada -> " + p;
        }

        public double totalPorCorte(int idCorte) {
            double total = 0;
            for (PerdidaCorte p : perdidas) {
                if (p.getIdCorte() == idCorte) total += p.getValorDolares();
            }
            return total;
        }

        public double totalAcumuladoGeneral() {
            double total = 0;
            for (PerdidaCorte p : perdidas) {
                total += p.getValorDolares();
            }
            return total;
        }

        public void imprimirReporte() {
            System.out.println("=== REPORTE DE PERDIDAS ECONOMICAS ===");
            for (PerdidaCorte p : perdidas) {
                System.out.println(p);
            }
            System.out.printf("Total Corte #1: $%.2f USD%n", totalPorCorte(1));
            System.out.printf("Total Corte #2: $%.2f USD%n", totalPorCorte(2));
            System.out.printf("ACUMULADO GENERAL: $%.2f USD%n", totalAcumuladoGeneral());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        GestorEquipos gestorEquipos = new GestorEquipos();
        GestorCortes gestorCortes = new GestorCortes();
        GestorMetas gestorMetas = new GestorMetas();
        GestorContingenciaPerdidas gestorPlanPerdidas = new GestorContingenciaPerdidas();

        while (true) {
            System.out.println("\n=======================================================");
            System.out.println("  BORJATECH ENERGY - PUNTO 8 (CASOS DE PRUEBA CP1-CP10)");
            System.out.println("=======================================================");
            System.out.println("1. CP1  - RF-01: Registro exitoso de equipo");
            System.out.println("2. CP2  - RF-01: Error por potencia <= 0 o datos vacios");
            System.out.println("3. CP3  - RF-02: Consumo mensual (kWh), costo (USD) y ranking");
            System.out.println("4. CP4  - RF-03: Registro exitoso de corte de luz");
            System.out.println("5. CP5  - RF-03: Error hora fin <= hora inicio");
            System.out.println("6. CP6  - RF-04: Estado del corte y equipos en riesgo");
            System.out.println("7. CP7  - RF-05: Definir meta y bloquear duplicada");
            System.out.println("8. CP8  - RF-06: Evaluar consumo y nivel de alerta");
            System.out.println("9. CP9  - RF-07: Plan de contingencia por prioridad");
            System.out.println("10. CP10 - RF-08: Registrar perdidas y reporte de totales");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opcion para su captura: ");

            int op = sc.nextInt();
            sc.nextLine();
            System.out.println("-------------------------------------------------------");

            switch (op) {
                case 1:
                    System.out.println("[CP1 - RF-01] Entrada: Refrigeradora, 250W, 24h, CRITICO, 4h autonomia");
                    System.out.println(gestorEquipos.registrarEquipo("Refrigeradora", 250, 24, "CRITICO", 4));
                    break;

                case 2:
                    System.out.println("[CP2 - RF-01] Entrada: Congelador, 0W, 12h, CRITICO, 6h autonomia");
                    System.out.println(gestorEquipos.registrarEquipo("Congelador", 0, 12, "CRITICO", 6));
                    break;

                case 3:
                    GestorEquipos demoEq = new GestorEquipos();
                    demoEq.registrarEquipo("Refrigeradora", 250, 24, "CRITICO", 4);
                    demoEq.registrarEquipo("Foco LED", 15, 6, "PRESCINDIBLE", 0);
                    int dias = 30;
                    double tarifa = 0.12;
                    System.out.println("[CP3 - RF-02] Dias: " + dias + " | Tarifa: $" + tarifa + "/kWh");
                    for (EquipoElectrico eq : demoEq.rankingMayorConsumo(dias)) {
                        System.out.printf("- %s -> %.2f kWh | $%.2f USD%n",
                                eq.getNombre(),
                                eq.calcularConsumoMensualKwh(dias),
                                eq.calcularCostoMensual(dias, tarifa));
                    }
                    System.out.printf("TOTAL MENSUAL: %.2f kWh | $%.2f USD%n",
                            demoEq.calcularConsumoTotalMensual(dias),
                            demoEq.calcularCostoTotalMensual(dias, tarifa));
                    break;

                case 4:
                    System.out.println("[CP4 - RF-03] Entrada: 25/11/2026, 10.0 a 14.0, PROGRAMADO, Quitumbe");
                    System.out.println(gestorCortes.registrarCorte("25/11/2026", 10.0, 14.0, "PROGRAMADO", "Quitumbe"));
                    break;

                case 5:
                    System.out.println("[CP5 - RF-03] Entrada: 25/11/2026, 15.0 a 12.0, IMPREVISTO, La Carolina");
                    System.out.println(gestorCortes.registrarCorte("25/11/2026", 15.0, 12.0, "IMPREVISTO", "La Carolina"));
                    break;

                case 6:
                    GestorCortes demoCortes = new GestorCortes();
                    demoCortes.registrarCorte("25/11/2026", 10.0, 14.0, "PROGRAMADO", "Quitumbe");
                    CorteLuz c6 = demoCortes.buscarPorId(1);
                    double horaActual = 11.5;
                    c6.actualizarEstadoPorHoraActual(horaActual);

                    List<EquipoElectrico> eqs6 = new ArrayList<>();
                    eqs6.add(new EquipoElectrico(1, "Refrigeradora", 250, 24, "CRITICO", 4));
                    eqs6.add(new EquipoElectrico(2, "Router", 12, 24, "ESENCIAL", 1));
                    eqs6.add(new EquipoElectrico(3, "TV", 100, 4, "PRESCINDIBLE", 10));

                    System.out.println("[CP6 - RF-04] Hora actual: " + horaActual);
                    System.out.println(c6);
                    System.out.println("Equipos en riesgo (autonomia <= " + c6.calcularDuracionHoras() + "h):");
                    for (EquipoElectrico e : demoCortes.obtenerEquiposEnRiesgo(c6, eqs6)) {
                        System.out.println("  * " + e.getNombre() + " (Autonomia: " + e.getHorasAutonomia() + "h)");
                    }
                    break;

                case 7:
                    System.out.println("[CP7 - RF-05] Intento 1 (11/2026, 200 kWh): " + gestorMetas.definirMeta(11, 2026, 200.0));
                    System.out.println("[CP7 - RF-05] Intento 2 duplicado (11/2026, 250 kWh): " + gestorMetas.definirMeta(11, 2026, 250.0));
                    break;

                case 8:
                    MetaConsumo meta8 = new MetaConsumo(11, 2026, 200.0);
                    double consumo8 = 182.7;
                    System.out.printf("[CP8 - RF-06] Meta: %.2f kWh | Consumo: %.2f kWh%n", meta8.getMetaKwh(), consumo8);
                    System.out.printf("Cumplimiento: %.2f%%%n", meta8.calcularPorcentajeCumplimiento(consumo8));
                    System.out.println("Nivel de alerta: " + meta8.evaluarConsumo(consumo8));
                    System.out.println("Recomendacion: " + meta8.obtenerRecomendacion(consumo8));
                    break;

                case 9:
                    CorteLuz c9 = new CorteLuz(1, "25/11/2026", 10.0, 14.0, "PROGRAMADO", "Quitumbe");
                    List<EquipoElectrico> eqs9 = new ArrayList<>();
                    eqs9.add(new EquipoElectrico(1, "Lampara decorativa", 20, 3, "PRESCINDIBLE", 5));
                    eqs9.add(new EquipoElectrico(2, "Celular/Laptop", 65, 6, "ESENCIAL", 2));
                    eqs9.add(new EquipoElectrico(3, "Refrigeradora", 250, 24, "CRITICO", 4));
                    System.out.println("[CP9 - RF-07]");
                    gestorPlanPerdidas.generarPlanParaCorte(c9, eqs9);
                    break;

                case 10:
                    GestorContingenciaPerdidas demoPerdidas = new GestorContingenciaPerdidas();
                    System.out.println("[CP10 - RF-08]");
                    System.out.println(demoPerdidas.registrarPerdida(1, "Lacteos danados", 45.0));
                    System.out.println(demoPerdidas.registrarPerdida(1, "Helado derretido", 30.0));
                    System.out.println(demoPerdidas.registrarPerdida(2, "Venta no realizada", 50.0));
                    demoPerdidas.imprimirReporte();
                    break;

                case 0:
                    System.out.println("Saliendo...");
                    sc.close();
                    return;

                default:
                    System.out.println("Opcion no valida.");
            }
        }
    }
}