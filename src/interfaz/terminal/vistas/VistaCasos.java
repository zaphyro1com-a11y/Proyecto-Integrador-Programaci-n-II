package interfaz.terminal.vistas;

import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import modelo.casos.Caso;
import modelo.users.Usuario;
import negocio.ModuloCasos;
import utilidades.LectorConsola;

public class VistaCasos {

    //* Modulo Casos
    public static void moduloCasos(Scanner teclado, ModuloCasos casos, Usuario usuario){
        if (!PermisosTerminal.puedeAccederModulo(usuario, Modulo.CASOS)) {
            System.out.println("No tiene permisos para acceder a Casos.");
            return;
        }

        int[] opciones = PermisosTerminal.opcionesModulo(usuario, Modulo.CASOS);
        while (true) {
            Menus.menuPrincipalCasos(opciones);
            int seleccion = LectorConsola.leerInt(teclado, "Opcion >> ",
                    "Ingrese un numero entre 1-" + opciones.length, 1, opciones.length);
            int opcion = opciones[seleccion - 1];

            switch (opcion) {

                // Registrar
                case 1: registrarCaso(teclado, casos); break;

                // Mostrar todos los casos
                case 2:
                    if (PermisosTerminal.esCliente(usuario)) {
                        mostrarCasosCliente(teclado, casos);
                    } else {
                        mostrarCasos(teclado, casos);
                    }
                    break;

                // Actualizar
                case 3: actualizarCaso(teclado, casos); break;

                // Buscar Casos
                case 4: buscarCasos(teclado, casos, usuario); break;

                // Ver recomendaciones
                case 5: alertasCasos(teclado, casos); break;

                // Regresar
                case 6: return;

                default: System.out.println("Opcion incorrecta.");
            }

        }
    }

    public static void registrarCaso(Scanner teclado, ModuloCasos casos){

        System.out.println("==== REGISTRAR CASO ===="); 

        System.out.println("Ingrese el nombre de la persona desaparecida.");
        String nombre= LectorConsola.leerString(teclado, "Nombre >> ");

        System.out.println("Ingrese la edad de la persona desaparecida.");
        int edad = LectorConsola.leerInt(teclado, "Edad >> ", "Ingrese una edad entre 0-110", 0, 110);
        
        System.out.println("Ingrese las caracteristicas de la persona desaparecida.");
        System.out.println("Separe cada una en comas");
        String caracteristicas = LectorConsola.leerString(teclado, "Caracteristicas >> ");

        System.out.println("Ingrese su fecha de desaparicion (AAAA-MM-DD).");
        String fecha = LectorConsola.leerFecha(teclado, "Fecha >> ");

        System.out.println("Ingrese la hora de desaparicion (HH:mm).");
        String hora = LectorConsola.leerHora(teclado, "Hora >> ");

        System.out.println("Seleccione el nivel de salud informado.");
        System.out.println("1. Sano");
        System.out.println("2. Enfermo");
        System.out.println("3. Gravemente Enfermo");
        int opcionSalud = LectorConsola.leerInt(teclado, "Salud >> ",
            "Ingrese una opcion entre 1 y 3", 1, 3);
        String salud = opcionSalud == 1 ? "Sano"
            : opcionSalud == 2 ? "Enfermo" : "Gravemente Enfermo";

        System.out.println("Ingrese la provincia en la que fue visto (ultima conocida).");
        String provincia = LectorConsola.leerString(teclado, "Provincia >> ");

        System.out.println("Ingrese el lugar de su desaparicion (ultimo conocido).");
        String lugar = LectorConsola.leerString(teclado, "Lugar >> ");

        System.out.println("Ingrese el contacto mas cercano a la victima (celular).");
        String contacto= LectorConsola.leerNumeroMovil(teclado, "contacto >> ");

        // Comprobar objetivos del usuario
        System.out.println("Desea guardar el caso [si/no]");
        if(!LectorConsola.elegirOpcion(teclado, ">> ")){
            System.out.println("No se guardo el caso.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }

        // Registrar
        int codigo = casos.registrarCaso(nombre, edad, caracteristicas, fecha,
            hora, salud, lugar, contacto, provincia);

        // Confirmar informacion con el usuario
        if(codigo > 0){
            System.out.println("Caso registrado con codigo: " + codigo);
            System.out.println("Fecha y hora de registro: "
                    + casos.buscarCaso(codigo).getFechaHoraRegistro());
        
        } else { System.out.println("No se pudo registrar el caso"); }

        LectorConsola.pausar(teclado, "Presione ENTER para continuar");

    }

    public static void mostrarCasos(Scanner teclado, ModuloCasos casos){

        //Mostrar Registros sin detallar
        if(mostrarCasosSimple(teclado, casos) == -1){
            System.out.println("Registros: 0.\n Regresando...");
            return ;

        }

        // Solicitar un registro en especifico y mostrar sus detalles
        System.out.println("Seleccione un registro.");
        Caso casoSeleccionado = casos.buscarCaso(LectorConsola.leerInt(teclado, "Codigo >> "));

        // Mostrar detalles
        if(casoSeleccionado == null){
            System.out.println("El registro de caso seleccionado no existe");
            return;
        }

        int actualizaciones = casoSeleccionado.getNumeroActualizaciones();

        System.out.println("+-----------------------------------------------------------+");
         System.out.printf("| REGISTRO %-6d                      [ %-16.16s]  |\n", casoSeleccionado.getCodigo(), casoSeleccionado.getEstado());
        System.out.println("+-----------------------------------------------------------+");
         System.out.printf("| Desaparicion : %-10.10s                                 |\n", casoSeleccionado.getFechaDesaparicion());
         System.out.printf("| Hora         : %-20.20s                       |\n", casoSeleccionado.getHoraDesaparicion() == null ? "No confirmada" : casoSeleccionado.getHoraDesaparicion());
         System.out.printf("| Salud        : %-20.20s                       |\n", casoSeleccionado.getSalud());
         System.out.printf("| Registrado   : %-19.19s                       |\n", casoSeleccionado.getFechaHoraRegistro() == null ? "No disponible" : formatearFechaHora(casoSeleccionado.getFechaHoraRegistro()));
         System.out.printf("| Provincia    : %-20.20s                       |\n", casoSeleccionado.getProvincia());
         System.out.printf("| Lugar        : %-20.20s                       |\n", casoSeleccionado.getLugar());
        System.out.println("|                                                           |");
        System.out.println("| Caracteristicas:                                          |");
         System.out.printf("| %-57.57s |\n", casoSeleccionado.getCaracteristicas());
         System.out.printf("| Contacto : %-10.10s                                     |\n", casoSeleccionado.getContactoFamiliar());
        System.out.println("+-----------------------------------------------------------+");
        System.out.println("|                        HISTORIAL                          |");
        System.out.println("+-----------------------------------------------------------+");
        for (int i= 0; i < actualizaciones; i++ ){
            System.out.printf("| [%d] %-10.10s                                            |\n", i+1, casoSeleccionado.getFechaUltimaActualizacion(i));
            System.out.printf("|     %-53.53s |\n", casoSeleccionado.getMotivoUltimaActualizacion(i));

        }
        System.out.println("+-----------------------------------------------------------+");

        LectorConsola.pausar(teclado, "Presione ENTER para continuar");

    }

    public static void actualizarCaso(Scanner teclado, ModuloCasos casos){

        System.out.println("==== ACTUALIZAR CASO ====");
        
        //mostrar registros sin detalle
        mostrarCasosSimple(teclado, casos);

        // Solicitar un registro en especifico y actualizar sus datos
        System.out.println("Seleccione un registro.");
        Caso casoSeleccionado = casos.buscarCaso(LectorConsola.leerInt(teclado, "Codigo >> "));
        
        if(casoSeleccionado == null){
            System.out.println("El registro de caso seleccionado no existe");
            return;
        }

        // Seleccionar Estado
        Caso.estadoCasos estado = null;
        System.out.println("---- Estado ----");
        System.out.println(" (1) Abierto");
        System.out.println(" (2) En Seguimiento");
        System.out.println(" (3) cerrado");
        int opcion = LectorConsola.leerInt(teclado, "Estado >> ", "Opciones (1, 2, 3)", 1, 3);

        //Establecer estado
        if (opcion == 1) { estado= Caso.estadoCasos.ABIERTO; }
        else if (opcion == 2) { estado = Caso.estadoCasos.EN_SEGUIMIENTO; }
        else if (opcion == 3) { estado = Caso.estadoCasos.CERRADO; }
        else { System.out.println("Opcion Invalida"); }

        // Establecer motivos
        System.out.println("---- Motivo Cambio ----");
        System.out.println("Se recomienda eleguir entre [Encontrado/Fallido] u otro si el motivo no encaja con esas opciones");
        String motivo = LectorConsola.leerString(teclado, "Motivo >> ");

        if(casos.actualizarEstado(casoSeleccionado.getCodigo(), estado, motivo) == 1){
            System.out.println("Caso actualizado con exito!");

        }else { System.out.println("No se logro actualizar el caso"); }

    }

    public static int mostrarCasosSimple(Scanner teclado, ModuloCasos casos){

        if( casos.consultar() == null ){
            System.out.println("No se encontraron registros.");
            return -1;

        }

        System.out.println("==== REGISTROS ====");
        System.out.println("+--------+------------------+------------+-------------+");
        System.out.println("| Codigo |      Nombre      |   Fecha    |   Estado    |");
        System.out.println("+--------+------------------+------------+-------------+");

        for(Caso caso : casos.consultar()){
            System.out.printf("| %-6d | %-16.16s | %-10.10s | %-11.11s |\n",
                                caso.getCodigo(), caso.getNombre(), caso.getFechaDesaparicion(), caso.getEstado());

        }
        System.out.println("+--------+------------------+------------+-------------+");

        return 1;

    }

    public static void mostrarCasosCliente(Scanner teclado, ModuloCasos casos) {
        ArrayList<Caso> registros = casos.consultar();
        if (registros == null || registros.isEmpty()) {
            System.out.println("No se encontraron registros de casos.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }

        System.out.println("==== INFORMACION PUBLICA DE CASOS ====");
        for (Caso caso : registros) {
            System.out.println("Codigo: " + caso.getCodigo());
            System.out.println("Nombre: " + caso.getNombre());
            System.out.println("Estado: " + caso.getEstado());
            System.out.println("Fecha: " + caso.getFechaDesaparicion());
            System.out.println("Provincia: " + caso.getProvincia());
            System.out.println("Caracteristicas: " + caso.getCaracteristicas());
            System.out.println("---------------------------------------");
        }
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    public static void buscarCasos(Scanner teclado, ModuloCasos casos, Usuario usuario){

        System.out.println("==== BUSCAR CASOS ====");

        if(casos.consultar() == null) { 
            System.out.println("No se encontraron registros de casos.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar...");
            return;

        }

        System.out.print("Estado >> ");
        String estado = teclado.nextLine();
        System.out.print("Provincia >> ");
        String provincia = teclado.nextLine();

        ArrayList<Caso> casosEncontrados = new ArrayList<>();

        if (provincia != null && estado != null){
            casosEncontrados = casos.buscarCasos(estado, provincia);

        }else if (provincia != null ){
            casosEncontrados = casos.buscarCasos(estado, provincia);

        }else{
            System.out.println("Se necesita al menos los datos de la provincia para continuar la busqueda");
            LectorConsola.pausar(teclado, "Regresando...\nPresione ENTER para continuar");
            return;

        }

        ModuloCasos casosTmp = new ModuloCasos(casosEncontrados);

        if (PermisosTerminal.esCliente(usuario)) {
            mostrarCasosCliente(teclado, casosTmp);
        } else {
            mostrarCasos(teclado, casosTmp);
        }

    }

    public static void alertasCasos(Scanner teclado, ModuloCasos casos){

        System.out.println("==== RECOMENDACIONES DE CASOS ====");
        mostrarRecomendaciones("Busqueda (hasta 24 h)", casos.recomendacionBusqueda());
        mostrarRecomendaciones("Analisis y busqueda (mas de 24 y hasta 48 h)",
                casos.recomendacionAnalisisYBusqueda());
        mostrarRecomendaciones("Analisis (mas de 48 h)", casos.recomendacionAnalisis());
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");

    }

    private static String formatearFechaHora(String fechaHora) {
        DateTimeFormatter formatoVisible = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try {
            return LocalDateTime.parse(fechaHora, formatoVisible).format(formatoVisible);
        } catch (RuntimeException e) {
            try {
                return LocalDateTime.parse(fechaHora).format(formatoVisible);
            } catch (RuntimeException ignorado) {
                return fechaHora;
            }
        }
    }

    private static void mostrarRecomendaciones(String titulo,
            ArrayList<ModuloCasos.PrioridadCaso> recomendaciones) {
        System.out.println();
        System.out.println("-- " + titulo + " --");
        if (recomendaciones.isEmpty()) {
            System.out.println("Sin casos en este grupo.");
            return;
        }

        for (ModuloCasos.PrioridadCaso prioridad : recomendaciones) {
            Caso caso = prioridad.getCaso();
            System.out.printf("Caso %d | %s | desaparicion %s %s | salud: %s%n\n",
                    caso.getCodigo(), caso.getNombre(), caso.getFechaDesaparicion(),
                    caso.getHoraDesaparicion(), caso.getSalud());

        }

    }

}
