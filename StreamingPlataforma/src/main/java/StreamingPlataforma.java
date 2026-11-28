import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class StreamingPlataforma {

    // Singleton
    public static class CatalogoServicio {
        private static CatalogoServicio instancia;
        private Map<String, String> peliculas;

        private CatalogoServicio() {
            peliculas = new HashMap<>();
            String[] generos = {"Acción", "Ciencia Ficción", "Drama", "Comedia", "Terror", "Suspenso", "Animación"};
            String[] titulosBase = {
                "Inception", "Interstellar", "The Matrix", "Gladiador", "Titanic",
                "Avatar", "Avengers", "Joker", "Batman", "Spider-Man",
                "Interestelar", "Pulp Fiction", "Fight Club", "Forrest Gump", "El Padrino",
                "Toy Story", "Shrek", "Buscando a Nemo", "Up", "Coco",
                "Parasitos", "Whiplash", "Gladiator II", "Dune", "Oppenheimer",
                "Barbie", "Deadpool", "Logan", "Tenet", "The Batman",
                "Blade Runner", "Alien", "Terminator", "Jurassic Park", "Volver al Futuro",
                "El Señor de los Anillos", "Star Wars", "Harry Potter", "Matrix Resurrections", "Wakanda Forever",
                "The Whale", "The Menu", "Bullet Train", "Top Gun Maverick", "Elvis",
                "The Flash", "Aquaman", "Black Adam", "Thor Love and Thunder", "Doctor Strange"
            };

            for (int i = 0; i < titulosBase.length; i++) {
                String id = String.format("V%03d", (i + 1));
                String genero = generos[i % generos.length];
                peliculas.put(id, titulosBase[i] + " (" + genero + ")");
            }
        }

        public static synchronized CatalogoServicio obtenerInstancia() {
            if (instancia == null) {
                instancia = new CatalogoServicio();
            }
            return instancia;
        }

        public void mostrarCatalogo() {
            System.out.println("\n--- Catálogo de Contenidos ---");
            List<String> idsOrdenados = new ArrayList<>(peliculas.keySet());
            Collections.sort(idsOrdenados);

            for (String id : idsOrdenados) {
                System.out.println("ID: [" + id + "] -> " + peliculas.get(id));
            }
        }

        public boolean existe(String id) {
            return peliculas.containsKey(id);
        }

        public String obtenerTitulo(String id) {
            return peliculas.get(id);
        }
    }

    // Builder
    public static class SesionReproduccion {
        private String dispositivo;
        private boolean subtitulos;
        private int volumen;

        private SesionReproduccion(Builder builder) {
            this.dispositivo = builder.dispositivo;
            this.subtitulos = builder.subtitulos;
            this.volumen = builder.volumen;
        }

        public String getDispositivo() {
            return dispositivo;
        }

        public boolean isSubtitulos() {
            return subtitulos;
        }

        public int getVolumen() {
            return volumen;
        }

        public void aplicarConfiguracion() {
            System.out.println("Configurando sesión en [" + dispositivo +
                               "] | Subtítulos: " + (subtitulos ? "Activados" : "Desactivados") +
                               " | Volumen: " + volumen + "%");
        }

        public static class Builder {
            private String dispositivo = "SmartTV";
            private boolean subtitulos = true;
            private int volumen = 50;

            public Builder setDispositivo(String dispositivo) {
                this.dispositivo = dispositivo;
                return this;
            }

            public Builder setSubtitulos(boolean subtitulos) {
                this.subtitulos = subtitulos;
                return this;
            }

            public Builder setVolumen(int volumen) {
                this.volumen = volumen;
                return this;
            }

            public SesionReproduccion construir() {
                return new SesionReproduccion(this);
            }
        }
    }

    // Composite
    public interface ComponenteMultimedia {
        String getNombre();
        void reproducir();
        int obtenerDuracionTotal();
    }

    public static class VideoItem implements ComponenteMultimedia {
        private String titulo;
        private int duracionMin;

        public VideoItem(String titulo, int duracionMin) {
            this.titulo = titulo;
            this.duracionMin = duracionMin;
        }

        @Override
        public String getNombre() {
            return titulo;
        }

        @Override
        public void reproducir() {
            System.out.println("Reproduciendo video: " + titulo + " (" + duracionMin + " mins)");
        }

        @Override
        public int obtenerDuracionTotal() {
            return duracionMin;
        }
    }

    public static class Playlist implements ComponenteMultimedia {
        private String nombrePlaylist;
        private List<ComponenteMultimedia> elementos = new ArrayList<>();

        public Playlist(String nombrePlaylist) {
            this.nombrePlaylist = nombrePlaylist;
        }

        @Override
        public String getNombre() {
            return nombrePlaylist;
        }

        public void agregar(ComponenteMultimedia componente) {
            elementos.add(componente);
        }

        public boolean estaVacia() {
            return elementos.isEmpty();
        }

        @Override
        public void reproducir() {
            System.out.println("Reproduciendo Playlist: " + nombrePlaylist);
            for (ComponenteMultimedia c : elementos) {
                c.reproducir();
            }
        }

        @Override
        public int obtenerDuracionTotal() {
            int total = 0;
            for (ComponenteMultimedia c : elementos) {
                total += c.obtenerDuracionTotal();
            }
            return total;
        }
    }

    // Adapter
    public interface AlmacenamientoCloud {
        void descargarStreamVideo(String idVideo);
    }

    public static class AwsS3StorageLegado {
        public void getObjectFromS3Bucket(String s3Key) {
            System.out.println("Conectando con el bucket y descargando stream de: " + s3Key);
        }
    }

    public static class CloudStorageAdapter implements AlmacenamientoCloud {
        private AwsS3StorageLegado awsS3;

        public CloudStorageAdapter(AwsS3StorageLegado awsS3) {
            this.awsS3 = awsS3;
        }

        @Override
        public void descargarStreamVideo(String idVideo) {
            awsS3.getObjectFromS3Bucket("video_asset_" + idVideo + ".mp4");
        }
    }

    // Strategy
    public interface EstrategiaBitrate {
        String aplicarBitrate();
    }

    public static class Calidad4KUltra implements EstrategiaBitrate {
        @Override
        public String aplicarBitrate() {
            String msg = "Red Alta (Fibra óptica): Bitrate ajustado a 4K Ultra HD (50 Mbps).";
            System.out.println(msg);
            return msg;
        }
    }

    public static class Calidad1080pHD implements EstrategiaBitrate {
        @Override
        public String aplicarBitrate() {
            String msg = "Red Media (Wi-Fi): Bitrate ajustado a 1080p Full HD (10 Mbps).";
            System.out.println(msg);
            return msg;
        }
    }

    public static class CalidadAhorroDatos implements EstrategiaBitrate {
        @Override
        public String aplicarBitrate() {
            String msg = "Red Baja (Datos móviles): Bitrate ajustado a 480p SD (2 Mbps - Ahorro de datos).";
            System.out.println(msg);
            return msg;
        }
    }

    public static class ReproductorContexto {
        private EstrategiaBitrate estrategia;

        public void setEstrategia(EstrategiaBitrate estrategia) {
            this.estrategia = estrategia;
        }

        public String ejecutarCalidad() {
            if (estrategia == null) {
                estrategia = new Calidad1080pHD();
            }
            return estrategia.aplicarBitrate();
        }
    }

    // Memento
    public static class MementoPosicion {
        private final String idVideo;
        private final int segundo;

        public MementoPosicion(String idVideo, int segundo) {
            this.idVideo = idVideo;
            this.segundo = segundo;
        }

        public String getIdVideo() {
            return idVideo;
        }

        public int getSegundo() {
            return segundo;
        }
    }

    public static class HistorialProgreso {
        private String idVideoActual;
        private int segundoActual;
        private final Map<String, MementoPosicion> progresosGuardados = new HashMap<>();

        public void iniciarVideo(String idVideo, int segundoInicial) {
            this.idVideoActual = idVideo;
            this.segundoActual = segundoInicial;
        }

        public int getSegundoActual() {
            return segundoActual;
        }

        public boolean tieneProgresoGuardado(String idVideo) {
            return progresosGuardados.containsKey(idVideo);
        }

        public int obtenerSegundoGuardado(String idVideo) {
            MementoPosicion m = progresosGuardados.get(idVideo);
            return (m != null) ? m.getSegundo() : 0;
        }

        public void verVideo(int segundosAvanzados) {
            this.segundoActual += segundosAvanzados;
            System.out.println("Reproduciendo [" + idVideoActual + "]... segundo actual: " + segundoActual);
        }

        public MementoPosicion guardarEstado() {
            MementoPosicion memento = new MementoPosicion(idVideoActual, segundoActual);
            progresosGuardados.put(idVideoActual, memento);
            System.out.println("Progreso guardado para [" + idVideoActual + "] en el segundo: " + segundoActual);
            return memento;
        }

        public void restaurarEstado(MementoPosicion memento) {
            if (memento != null) {
                this.idVideoActual = memento.getIdVideo();
                this.segundoActual = memento.getSegundo();
                System.out.println("Retomando [" + idVideoActual + "] en el segundo: " + segundoActual);
            }
        }
    }

    public static boolean leerRespuestaSI_NO(Scanner scanner, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("si")) {
                return true;
            } else if (input.equals("no")) {
                return false;
            } else {
                System.out.println("Error: Debe escribir 'si' o 'no'.");
            }
        }
    }

    public static int leerEnteroRango(Scanner scanner, String mensaje, int min, int max) {
        int valor = -1;
        while (true) {
            System.out.print(mensaje);
            if (scanner.hasNextInt()) {
                valor = scanner.nextInt();
                scanner.nextLine();
                if (valor >= min && valor <= max) {
                    return valor;
                } else {
                    System.out.println("Error: Opción fuera de rango (" + min + " a " + max + ").");
                }
            } else {
                System.out.println("Error: Ingrese un número válido.");
                scanner.next();
            }
        }
    }

    private static void gestionarPlaylists(Scanner scanner, CatalogoServicio catalogo, List<Playlist> playlists) {
        int subOp = 0;
        do {
            System.out.println("\n--- Gestión de Playlists ---");
            System.out.println("1. Crear nueva playlist");
            System.out.println("2. Agregar contenido del catálogo a una playlist");
            System.out.println("3. Agregar video personalizado o sub-playlist");
            System.out.println("4. Reproducir una playlist");
            System.out.println("5. Volver al menú principal");

            subOp = leerEnteroRango(scanner, "Seleccione una opción (1-5): ", 1, 5);

            switch (subOp) {
                case 1:
                    System.out.print("Ingrese el nombre de la nueva playlist: ");
                    String nombre = scanner.nextLine().trim();
                    if (nombre.isEmpty()) {
                        nombre = "Playlist #" + (playlists.size() + 1);
                    }
                    playlists.add(new Playlist(nombre));
                    System.out.println("Playlist creada: " + nombre);
                    break;

                case 2:
                    if (playlists.isEmpty()) {
                        System.out.println("Primero cree una playlist.");
                        break;
                    }
                    for (int i = 0; i < playlists.size(); i++) {
                        System.out.println((i + 1) + ". " + playlists.get(i).getNombre());
                    }
                    int idxDestino = leerEnteroRango(scanner, "Seleccione playlist destino: ", 1, playlists.size()) - 1;

                    catalogo.mostrarCatalogo();
                    System.out.print("Ingrese el ID del video a agregar (ej. V001): ");
                    String idVideo = scanner.nextLine().trim().toUpperCase();
                    if (!catalogo.existe(idVideo)) {
                        System.out.println("Error: El ID '" + idVideo + "' no existe.");
                        break;
                    }
                    int duracion = leerEnteroRango(scanner, "Ingrese duración estimada en minutos (1-300): ", 1, 300);
                    playlists.get(idxDestino).agregar(new VideoItem(catalogo.obtenerTitulo(idVideo), duracion));
                    System.out.println("Agregado a '" + playlists.get(idxDestino).getNombre() + "'.");
                    break;

                case 3:
                    if (playlists.isEmpty()) {
                        System.out.println("Primero cree una playlist.");
                        break;
                    }
                    for (int i = 0; i < playlists.size(); i++) {
                        System.out.println((i + 1) + ". " + playlists.get(i).getNombre());
                    }
                    int idxBase = leerEnteroRango(scanner, "Seleccione playlist destino: ", 1, playlists.size()) - 1;

                    System.out.println("1. Agregar video personalizado");
                    System.out.println("2. Agregar otra playlist como sub-lista");
                    int tipoElem = leerEnteroRango(scanner, "Seleccione opción (1-2): ", 1, 2);

                    if (tipoElem == 1) {
                        System.out.print("Título del video: ");
                        String tituloCustom = scanner.nextLine().trim();
                        if (tituloCustom.isEmpty()) {
                            tituloCustom = "Video Extra";
                        }
                        int durCustom = leerEnteroRango(scanner, "Duración en minutos (1-300): ", 1, 300);
                        playlists.get(idxBase).agregar(new VideoItem(tituloCustom, durCustom));
                        System.out.println("Video agregado.");
                    } else {
                        if (playlists.size() < 2) {
                            System.out.println("Necesita al menos 2 playlists para anidar una sub-lista.");
                            break;
                        }
                        for (int i = 0; i < playlists.size(); i++) {
                            if (i != idxBase) {
                                System.out.println((i + 1) + ". " + playlists.get(i).getNombre());
                            }
                        }
                        int idxSub = leerEnteroRango(scanner, "Seleccione la playlist a anidar: ", 1, playlists.size()) - 1;
                        if (idxSub == idxBase) {
                            System.out.println("No puede anidar la misma playlist dentro de sí misma.");
                            break;
                        }
                        playlists.get(idxBase).agregar(playlists.get(idxSub));
                        System.out.println("Sub-playlist agregada.");
                    }
                    break;

                case 4:
                    if (playlists.isEmpty()) {
                        System.out.println("No hay playlists creadas.");
                        break;
                    }
                    for (int i = 0; i < playlists.size(); i++) {
                        Playlist p = playlists.get(i);
                        System.out.println((i + 1) + ". " + p.getNombre() + " (" + p.obtenerDuracionTotal() + " mins)");
                    }
                    int idxRep = leerEnteroRango(scanner, "Seleccione playlist a reproducir: ", 1, playlists.size()) - 1;
                    Playlist seleccionada = playlists.get(idxRep);
                    if (seleccionada.estaVacia()) {
                        System.out.println("La playlist está vacía.");
                        break;
                    }
                    seleccionada.reproducir();
                    System.out.println("Duración total de la playlist: " + seleccionada.obtenerDuracionTotal() + " minutos.");
                    break;

                case 5:
                    break;
            }
        } while (subOp != 5);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CatalogoServicio catalogo = CatalogoServicio.obtenerInstancia();

        CloudStorageAdapter cloudStorage = new CloudStorageAdapter(new AwsS3StorageLegado());
        ReproductorContexto reproductorNet = new ReproductorContexto();
        HistorialProgreso historial = new HistorialProgreso();
        List<Playlist> playlists = new ArrayList<>();

        Playlist inicial = new Playlist("Maratón Estelar");
        inicial.agregar(new VideoItem(catalogo.obtenerTitulo("V001"), 148));
        inicial.agregar(new VideoItem(catalogo.obtenerTitulo("V002"), 169));
        playlists.add(inicial);

        int opcion = 0;
        do {
            System.out.println("\n========================================================");
            System.out.println("    PLATAFORMA DE STREAMING MULTIMEDIA");
            System.out.println("========================================================");
            System.out.println("1. Explorar Catálogo de Contenidos");
            System.out.println("2. Reproducir Contenido Seleccionado");
            System.out.println("3. Gestionar y Reproducir Playlists");
            System.out.println("4. Salir");

            opcion = leerEnteroRango(scanner, "Seleccione una opción (1-4): ", 1, 4);

            switch (opcion) {
                case 1:
                    catalogo.mostrarCatalogo();
                    break;

                case 2:
                    catalogo.mostrarCatalogo();
                    System.out.print("\nIngrese el ID del video a reproducir (ej. V001, V015): ");
                    String idVideo = scanner.nextLine().trim().toUpperCase();

                    if (!catalogo.existe(idVideo)) {
                        System.out.println("Error: El ID '" + idVideo + "' no existe en el catálogo.");
                        break;
                    }

                    String tituloPeli = catalogo.obtenerTitulo(idVideo);
                    System.out.println("\n--- Sesión para: " + tituloPeli + " [" + idVideo + "] ---");

                    System.out.println("Disponibles: 1. SmartTV  2. Smartphone  3. PC");
                    int dispOp = leerEnteroRango(scanner, "Seleccione dispositivo (1-3): ", 1, 3);
                    String disp = (dispOp == 1) ? "SmartTV" : (dispOp == 2) ? "Smartphone" : "PC";

                    boolean subs = leerRespuestaSI_NO(scanner, "¿Desea activar subtítulos? (si/no): ");

                    SesionReproduccion sesion = new SesionReproduccion.Builder()
                            .setDispositivo(disp)
                            .setSubtitulos(subs)
                            .setVolumen(75)
                            .construir();
                    sesion.aplicarConfiguracion();

                    cloudStorage.descargarStreamVideo(idVideo);

                    System.out.println("\nSeleccione calidad de red actual:");
                    System.out.println("1. Alta (Fibra óptica)");
                    System.out.println("2. Media (Wi-Fi)");
                    System.out.println("3. Baja (Datos móviles)");
                    int redOpt = leerEnteroRango(scanner, "Elija red (1-3): ", 1, 3);

                    if (redOpt == 1) {
                        reproductorNet.setEstrategia(new Calidad4KUltra());
                    } else if (redOpt == 2) {
                        reproductorNet.setEstrategia(new Calidad1080pHD());
                    } else {
                        reproductorNet.setEstrategia(new CalidadAhorroDatos());
                    }

                    reproductorNet.ejecutarCalidad();

                    int inicioSeg = 0;
                    if (historial.tieneProgresoGuardado(idVideo)) {
                        int segGuardado = historial.obtenerSegundoGuardado(idVideo);
                        System.out.println("\nExiste un progreso guardado para " + idVideo + " en el segundo " + segGuardado + ".");
                        boolean reanudar = leerRespuestaSI_NO(scanner, "¿Desea reanudar desde el segundo " + segGuardado + "? (si/no): ");
                        if (reanudar) {
                            inicioSeg = segGuardado;
                        }
                    }

                    historial.iniciarVideo(idVideo, inicioSeg);
                    System.out.println("\nReproduciendo contenido...");
                    historial.verVideo(150);
                    historial.verVideo(200);

                    boolean quiereGuardar = leerRespuestaSI_NO(scanner, "¿Desea salir y guardar el progreso actual de " + idVideo + "? (si/no): ");
                    if (quiereGuardar) {
                        MementoPosicion guardado = historial.guardarEstado();
                        System.out.println("Progreso guardado en segundo " + guardado.getSegundo() + ". Puede volver a reproducir " + idVideo + " desde la opción 2 para reanudar.");
                    } else {
                        System.out.println("Saliendo sin guardar cambios de progreso.");
                    }
                    break;

                case 3:
                    gestionarPlaylists(scanner, catalogo, playlists);
                    break;

                case 4:
                    System.out.println("Saliendo de la aplicación.");
                    break;
            }

        } while (opcion != 4);

        scanner.close();
    }
}