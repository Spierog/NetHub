NETHUB - Red Profesional de Networking
==============================

Como abrir en IntelliJ IDEA:
1. File -> Open... -> selecciona la carpeta "RedProfesional"
2. Marca "src" como Sources Root si IntelliJ no lo detecta solo
   (clic derecho sobre la carpeta src -> Mark Directory as -> Sources Root)
3. Ejecuta la clase App.java (paquete redprofesional.main)
   -> clic derecho sobre App.java -> Run 'App.main()'

Usuarios de prueba (ya cargados al iniciar la app):
  usuario: jperez   contraseña: 1234
  usuario: mrios    contraseña: 1234
  usuario: cgomez   contraseña: 1234

Estructura del proyecto:
  modelo/       -> Usuario, Publicacion, Notificacion, SolicitudConexion
  estructuras/  -> las 10 estructuras de datos implementadas a mano
  servicio/     -> logica de negocio que usa las estructuras
  vista/        -> interfaz grafica Swing (VentanaPrincipal)
  main/         -> App.java (punto de entrada)

Mapeo de temas del curso -> estructura -> donde se usa:
  Arreglo unidimensional      -> ArregloUsuarios       -> registro de usuarios
  Operaciones con arreglos    -> ArregloUsuarios        -> agregar/eliminar/buscar
  Arreglo bidimensional       -> MatrizConexiones        -> red de contactos
  Lista enlazada simple       -> ListaPublicaciones      -> muro de publicaciones y,
                                                             en otra instancia, la
                                                             lista de archivadas
  Lista doblemente enlazada   -> ListaNotificaciones     -> notificaciones
  Lista circular              -> ListaCircular           -> carrusel de sugerencias
  Ordenamiento                -> Ordenamiento            -> directorio A-Z / likes
  Pila                        -> PilaPublicaciones       -> deshacer el ultimo
                                                             archivado (LIFO)
  Cola                        -> Cola                    -> solicitudes pendientes
  Arbol (BST)                 -> ArbolBST                -> busqueda de usuarios

Cambios de UX respecto a la version anterior:
  - Los textos de la interfaz ya no mencionan la estructura de datos
    interna (eso vive en los comentarios del codigo, no en pantalla).
  - "Eliminar" una publicacion desde el Feed ahora tiene dos caminos
    distintos, con confirmacion antes de la accion irreversible:
      * "Archivar publicacion": la mueve a la pestaña "Archivados",
        de donde se puede "Desarchivar" en cualquier momento, o
        "Deshacer ultimo archivado" (usa la pila, LIFO) para revertir
        puntualmente el archivado mas reciente.
      * "Eliminar publicacion": borrado definitivo, no se guarda en
        ninguna estructura y no hay forma de recuperarla despues.
  - Al aceptar una solicitud de conexion solo se notifica a quien la
    envio; ya no se genera una notificacion redundante para quien
    aceptó, evitando el efecto de "doble notificacion".

NOTA: este proyecto se escribio y se revisó cuidadosamente a mano
(no se pudo compilar en este entorno por no contar con JDK/javac,
solo JRE). Si al abrirlo en IntelliJ aparece algún error puntual de
sintaxis, probablemente sea algo menor: cópiame el mensaje de error
y lo corregimos al toque.
