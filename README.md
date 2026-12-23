# Sistema de Gestión de Búsqueda de Personas - versión intermedia

Proyecto Java de consola preparado para IntelliJ IDEA y pensado para un proyecto de Programación II.

## Contenido utilizado
- Clases y objetos.
- Atributos `private` y `protected`.
- Constructores.
- Métodos.
- Encapsulamiento con getters y setters.
- Herencia con `extends` (`Caso extends Persona`) y `super`.
- Arreglos dinamicos para guardar registros.
- `Scanner`, `if`, `switch`, `while` y `for`.
- Persistencia de datos con la libreria `Gson`

No utiliza Swing, Maven, streams, lambdas.

## Módulos y responsables
1. Gestión y estado de casos — Leonardo Flores Gaona.
2. Reportes y avistamientos — Gabriel Rivera.
3. Organización y revisión de evidencias — Sebastián Paredes Pacheco.
4. Seguimiento de acciones de búsqueda — Matheo Cañarejo.
5. Estadísticas y reportes — Rut Cuvi.

## Estructura del proyecto
### `/lib` 
Librerias. aqui se guarda principalmente el .jar de la libreria *GSON*.
### `/recursos`
Los recursos son los archivos .json que nos permiten guardar y cargar informacion a cada uno de nuestros modulos.
### `/src`
LA fuente "source" de todo nuestro proyecto, aquí esta todo el código dividido en varios paquetes:
- `./interfaz:` Se encarga de administrar la forma en la que la informacion es vista por el usuario ya sea desde consola o en un futuro desde una GUI.
- `./modelo:` Define la estructura de las clases que nuestros modulos usaran para administrar y transformar información.
- `./negocio:` Aqui se encuentran los 5 modulos principales del proyecto, nuestros modulos organizan la informacion y la transforman en datos relevantes para un proceso de busqueda ficticio.
- `./persistencia:` Nuestro *GestoArchivos.java* se encarga de guardar y cargar nuestros casos, evidencias,avistamientos y acciones dentro de `./recursos`
- `./test:` Carpeta donde probamos o  clases antes de implmentarlas a nuestro main.
- `./utilidades:` Herramientas que nos permiten leer y validar la entrada del usuario desde terminal o una interfaz grafica.

## Cómo ejecutar
1. Descomprime el ZIP.
2. En IntelliJ IDEA abre la carpeta `Proyecto-Integrador-Programaci-n-II`.
3. Abre `src/interfaz/terminal/Terminal.java`.
4. Ejecuta el método `main`.
5. Se recomienda JDK 8 o superior.

## Nota Academica
Esta primera version es una aplicacion en consola para probar los metodos de cada clase y modulo. Los datos se guardan en archivos .json usando la librearia Gson. Usa únicamente información ficticia en las pruebas. El sistema es un prototipo académico y no sustituye ningun programa real para tratar casos de desaparición.
