package redprofesional.vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import redprofesional.estructuras.ListaCircular;
import redprofesional.estructuras.Ordenamiento;
import redprofesional.modelo.Notificacion;
import redprofesional.modelo.Publicacion;
import redprofesional.modelo.SolicitudConexion;
import redprofesional.modelo.Usuario;
import redprofesional.servicio.GestorConexiones;
import redprofesional.servicio.GestorNotificaciones;
import redprofesional.servicio.GestorPublicaciones;
import redprofesional.servicio.GestorUsuarios;

public class VentanaPrincipal extends JFrame {

    // Servicios (usan las estructuras de datos por debajo)
    private final GestorUsuarios gestorUsuarios = new GestorUsuarios();
    private final GestorConexiones gestorConexiones = new GestorConexiones(20);
    private final GestorPublicaciones gestorPublicaciones = new GestorPublicaciones();
    private final GestorNotificaciones gestorNotificaciones = new GestorNotificaciones();

    private Usuario usuarioActual;
    private ListaCircular sugerencias; // lista circular de perfiles sugeridos

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelContenedor = new JPanel(cardLayout);

    // Modelos de listas que se refrescan tras cada acción
    private DefaultListModel<Publicacion> modeloFeed;
    private DefaultListModel<Publicacion> modeloArchivadas;
    private DefaultListModel<Notificacion> modeloNotificaciones;
    private DefaultListModel<Usuario> modeloUsuarios;
    private DefaultListModel<SolicitudConexion> modeloSolicitudes;
    private JLabel etiquetaSugerencia;
    private JLabel etiquetaBienvenida;
    private JPanel panelAppActual; // referencia a la tarjeta "app" actualmente montada

    // Referencias que necesitan las clases anónimas de los botones
    private JTextField campoUsernameLogin;
    private JPasswordField campoPasswordLogin;
    private JTextArea campoNuevaPublicacion;
    private JList<Publicacion> listaFeed;
    private JList<Publicacion> listaArchivadas;
    private JList<Usuario> listaUsuarios;
    private JList<Notificacion> listaNotificaciones;

    // Botones que cambian de texto y de comportamiento al presionarlos dos veces (toggle)
    private JButton botonOrdenarLikes;
    private JButton botonAlfabetico;

    // Estado de los ordenamientos (para saber si hay que ordenar o deshacer al presionar)
    private boolean feedOrdenadoPorLikes = false;
    private boolean directorioOrdenadoAlfabeticamente = false;

    public VentanaPrincipal() {
        super("NetHub");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        panelContenedor.add(crearPanelLogin(), "login");
        add(panelContenedor);

        cargarDatosDemo();
    }

    // Un par de usuarios de ejemplo para poder probar la app sin registrar todo a mano.
    private void cargarDatosDemo() {
        gestorUsuarios.registrar("jperez", "1234", "Juan Pérez", "Ingeniero de Software");
        gestorUsuarios.registrar("mrios", "1234", "María Ríos", "Diseñadora UX");
        gestorUsuarios.registrar("cgomez", "1234", "Carlos Gómez", "Analista de Datos");
    }

    // ---------------------------------------------------------------
    // LOGIN
    // ---------------------------------------------------------------
    private JPanel crearPanelLogin() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("NetHub", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        campoUsernameLogin = new JTextField(15);
        campoPasswordLogin = new JPasswordField(15);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        panel.add(campoUsernameLogin, gbc);
        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        panel.add(campoPasswordLogin, gbc);

        JButton botonIngresar = new JButton("Ingresar");
        JButton botonRegistrar = new JButton("Registrarme");
        JPanel panelBotones = new JPanel();
        panelBotones.add(botonIngresar);
        panelBotones.add(botonRegistrar);
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(panelBotones, gbc);

        JLabel etiquetaAyuda = new JLabel(
                "<html><i>Usuarios demo: jperez / mrios / cgomez, contraseña: 1234</i></html>",
                SwingConstants.CENTER);
        gbc.gridy = 4;
        panel.add(etiquetaAyuda, gbc);

        botonIngresar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                intentarIngresar();
            }
        });

        botonRegistrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                registrarNuevoUsuario();
            }
        });

        return panel;
    }

    private void intentarIngresar() {
        String username = campoUsernameLogin.getText().trim();
        String password = new String(campoPasswordLogin.getPassword());
        Usuario u = gestorUsuarios.login(username, password);
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.",
                    "Error de ingreso", JOptionPane.ERROR_MESSAGE);
            return;
        }
        usuarioActual = u;
        campoPasswordLogin.setText("");
        mostrarPantallaPrincipal();
    }

    private void registrarNuevoUsuario() {
        JTextField campoUsername = new JTextField();
        JTextField campoNombre = new JTextField();
        JTextField campoProfesion = new JTextField();
        JPasswordField campoPassword = new JPasswordField();

        Object[] campos = {
                "Usuario:", campoUsername,
                "Nombre completo:", campoNombre,
                "Profesión:", campoProfesion,
                "Contraseña:", campoPassword
        };

        int opcion = JOptionPane.showConfirmDialog(this, campos, "Registro de nuevo usuario",
                JOptionPane.OK_CANCEL_OPTION);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        String username = campoUsername.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El usuario no puede estar vacío.");
            return;
        }

        Usuario nuevo = gestorUsuarios.registrar(username, new String(campoPassword.getPassword()),
                campoNombre.getText().trim(), campoProfesion.getText().trim());

        if (nuevo == null) {
            JOptionPane.showMessageDialog(this, "Ese nombre de usuario ya existe.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "¡Usuario registrado con éxito! Ya puedes ingresar.");
        }
    }

    // ---------------------------------------------------------------
    // PANTALLA PRINCIPAL (tras login)
    // ---------------------------------------------------------------
    private void mostrarPantallaPrincipal() {
        // Reconstruye la lista circular de sugerencias con los demás usuarios
        sugerencias = new ListaCircular();
        Usuario[] todosLosUsuarios = gestorUsuarios.listarTodos();
        for (int i = 0; i < todosLosUsuarios.length; i++) {
            if (todosLosUsuarios[i].getId() != usuarioActual.getId()) {
                sugerencias.agregar(todosLosUsuarios[i]);
            }
        }

        // Reinicia el estado de los ordenamientos cada vez que se entra a la app
        feedOrdenadoPorLikes = false;
        directorioOrdenadoAlfabeticamente = false;

        JPanel panelApp = new JPanel(new BorderLayout());

        etiquetaBienvenida = new JLabel("  Bienvenido/a, " + usuarioActual.getNombreCompleto() + "  ");
        etiquetaBienvenida.setFont(new Font("SansSerif", Font.BOLD, 14));

        JButton botonCerrarSesion = new JButton("Cerrar sesión");
        botonCerrarSesion.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                usuarioActual = null;
                cardLayout.show(panelContenedor, "login");
            }
        });

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.add(etiquetaBienvenida, BorderLayout.WEST);
        JPanel panelBotonesSuperior = new JPanel();
        panelBotonesSuperior.add(botonCerrarSesion);
        barraSuperior.add(panelBotonesSuperior, BorderLayout.EAST);

        JTabbedPane pestañas = new JTabbedPane();
        pestañas.addTab("Feed", crearPanelFeed());
        pestañas.addTab("Archivados", crearPanelArchivados());
        pestañas.addTab("Conexiones", crearPanelConexiones());
        pestañas.addTab("Notificaciones", crearPanelNotificaciones());
        pestañas.addTab("Sugerencias", crearPanelSugerencias());

        panelApp.add(barraSuperior, BorderLayout.NORTH);
        panelApp.add(pestañas, BorderLayout.CENTER);

        // Reemplaza la tarjeta "app" anterior (si existía) en vez de apilarla
        if (panelAppActual != null) {
            panelContenedor.remove(panelAppActual);
        }
        panelAppActual = panelApp;
        panelContenedor.add(panelApp, "app");
        cardLayout.show(panelContenedor, "app");
        revalidate();
        repaint();
    }

    // ---------------------------------------------------------------
    // TAB: FEED (lista enlazada simple + ordenamiento; archivar usa la pila)
    // ---------------------------------------------------------------
    private JPanel crearPanelFeed() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        campoNuevaPublicacion = new JTextArea(3, 30);
        campoNuevaPublicacion.setLineWrap(true);
        JScrollPane scrollNueva = new JScrollPane(campoNuevaPublicacion);

        JButton botonPublicar = new JButton("Publicar");
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 5));
        panelSuperior.add(new JLabel("¿Qué quieres compartir?"), BorderLayout.NORTH);
        panelSuperior.add(scrollNueva, BorderLayout.CENTER);
        panelSuperior.add(botonPublicar, BorderLayout.SOUTH);

        modeloFeed = new DefaultListModel<Publicacion>();
        listaFeed = new JList<Publicacion>(modeloFeed);
        listaFeed.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollFeed = new JScrollPane(listaFeed);

        JButton botonLike = new JButton("Me gusta");
        JButton botonArchivar = new JButton("Archivar publicación");
        JButton botonEliminar = new JButton("Eliminar publicación");
        botonOrdenarLikes = new JButton("Más populares");

        JPanel panelInferior = new JPanel();
        panelInferior.add(botonLike);
        panelInferior.add(botonArchivar);
        panelInferior.add(botonEliminar);
        panelInferior.add(botonOrdenarLikes);

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(scrollFeed, BorderLayout.CENTER);
        panel.add(panelInferior, BorderLayout.SOUTH);

        botonPublicar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                String contenido = campoNuevaPublicacion.getText().trim();
                if (contenido.isEmpty()) {
                    return;
                }
                gestorPublicaciones.crearPublicacion(usuarioActual, contenido);
                campoNuevaPublicacion.setText("");
                feedOrdenadoPorLikes = false;
                botonOrdenarLikes.setText("Más populares");
                refrescarFeed();
            }
        });

        botonLike.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                Publicacion seleccionada = listaFeed.getSelectedValue();
                if (seleccionada == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this, "Selecciona una publicación primero.");
                    return;
                }
                seleccionada.darLike();
                refrescarListaFeedManteniendoOrden();
            }
        });

        // Archiva la publicación seleccionada (tema Pila: registra el movimiento para poder deshacerlo).
        botonArchivar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                Publicacion seleccionada = listaFeed.getSelectedValue();
                if (seleccionada == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "Selecciona la publicación que quieres archivar.");
                    return;
                }
                gestorPublicaciones.archivarPublicacion(usuarioActual, seleccionada);
                feedOrdenadoPorLikes = false;
                botonOrdenarLikes.setText("Más populares");
                refrescarFeed();
                refrescarArchivadas();
            }
        });

        // Elimina la publicación seleccionada de forma definitiva: no queda
        // en Archivados ni en ninguna otra estructura, así que no hay
        // manera de recuperarla después.
        botonEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                Publicacion seleccionada = listaFeed.getSelectedValue();
                if (seleccionada == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "Selecciona la publicación que quieres eliminar.");
                    return;
                }
                int confirmacion = JOptionPane.showConfirmDialog(VentanaPrincipal.this,
                        "Esta publicación se eliminará para siempre y no se podrá recuperar.\n¿Quieres continuar?",
                        "Eliminar publicación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirmacion != JOptionPane.YES_OPTION) {
                    return;
                }
                gestorPublicaciones.eliminarPublicacionDefinitivamente(usuarioActual, seleccionada);
                feedOrdenadoPorLikes = false;
                botonOrdenarLikes.setText("Más populares");
                refrescarFeed();
            }
        });

        // Botón de dos estados: ordena por likes, y si se presiona de nuevo, deshace el orden.
        botonOrdenarLikes.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                if (!feedOrdenadoPorLikes) {
                    Publicacion[] ordenadas = gestorPublicaciones.obtenerMuroOrdenadoPorLikes(usuarioActual);
                    modeloFeed.clear();
                    for (int i = 0; i < ordenadas.length; i++) {
                        modeloFeed.addElement(ordenadas[i]);
                    }
                    feedOrdenadoPorLikes = true;
                    botonOrdenarLikes.setText("Más recientes");
                } else {
                    refrescarFeed();
                    feedOrdenadoPorLikes = false;
                    botonOrdenarLikes.setText("Más populares");
                }
            }
        });

        refrescarFeed();
        return panel;
    }

    /** Refresca el feed respetando el orden actual (normal u ordenado por likes). */
    private void refrescarListaFeedManteniendoOrden() {
        if (feedOrdenadoPorLikes) {
            Publicacion[] ordenadas = gestorPublicaciones.obtenerMuroOrdenadoPorLikes(usuarioActual);
            modeloFeed.clear();
            for (int i = 0; i < ordenadas.length; i++) {
                modeloFeed.addElement(ordenadas[i]);
            }
        } else {
            refrescarFeed();
        }
    }

    /** Refresca el feed en el orden original del muro (más reciente primero). */
    private void refrescarFeed() {
        if (modeloFeed == null) {
            return;
        }
        modeloFeed.clear();
        Publicacion[] muro = gestorPublicaciones.obtenerMuro(usuarioActual);
        for (int i = 0; i < muro.length; i++) {
            modeloFeed.addElement(muro[i]);
        }
    }

    // ---------------------------------------------------------------
    // TAB: ARCHIVADOS (misma lista enlazada simple que el muro, en otra
    // instancia; cada archivado queda registrado en la pila del usuario
    // para poder deshacer específicamente el más reciente).
    // ---------------------------------------------------------------
    private JPanel crearPanelArchivados() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Publicaciones archivadas"), BorderLayout.NORTH);

        modeloArchivadas = new DefaultListModel<Publicacion>();
        listaArchivadas = new JList<Publicacion>(modeloArchivadas);
        panel.add(new JScrollPane(listaArchivadas), BorderLayout.CENTER);

        JButton botonDesarchivar = new JButton("Desarchivar");
        JButton botonDeshacerUltimo = new JButton("Deshacer último archivado");
        JPanel panelBotones = new JPanel();
        panelBotones.add(botonDesarchivar);
        panelBotones.add(botonDeshacerUltimo);
        panel.add(panelBotones, BorderLayout.SOUTH);

        botonDesarchivar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                Publicacion seleccionada = listaArchivadas.getSelectedValue();
                if (seleccionada == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "Selecciona la publicación que quieres desarchivar.");
                    return;
                }
                gestorPublicaciones.desarchivarPublicacion(usuarioActual, seleccionada);
                feedOrdenadoPorLikes = false;
                if (botonOrdenarLikes != null) {
                    botonOrdenarLikes.setText("Más populares");
                }
                refrescarFeed();
                refrescarArchivadas();
            }
        });

        // Desapila el último movimiento de archivado (tema Pila, LIFO) y
        // devuelve esa publicación puntual al muro.
        botonDeshacerUltimo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                Publicacion recuperada = gestorPublicaciones.deshacerArchivado(usuarioActual);
                if (recuperada == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this, "No hay nada que deshacer.");
                    return;
                }
                feedOrdenadoPorLikes = false;
                if (botonOrdenarLikes != null) {
                    botonOrdenarLikes.setText("Más populares");
                }
                refrescarFeed();
                refrescarArchivadas();
            }
        });

        refrescarArchivadas();
        return panel;
    }

    private void refrescarArchivadas() {
        if (modeloArchivadas == null) {
            return;
        }
        modeloArchivadas.clear();
        Publicacion[] archivadas = gestorPublicaciones.obtenerArchivadas(usuarioActual);
        for (int i = 0; i < archivadas.length; i++) {
            modeloArchivadas.addElement(archivadas[i]);
        }
    }

    // ---------------------------------------------------------------
    // TAB: CONEXIONES (matriz de adyacencia + cola + BST + arreglo/ordenamiento)
    // ---------------------------------------------------------------
    private JPanel crearPanelConexiones() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Columna izquierda: directorio de usuarios ---
        JPanel panelIzquierdo = new JPanel(new BorderLayout(5, 5));
        modeloUsuarios = new DefaultListModel<Usuario>();
        listaUsuarios = new JList<Usuario>(modeloUsuarios);
        panelIzquierdo.add(new JLabel("Directorio de usuarios:"), BorderLayout.NORTH);
        panelIzquierdo.add(new JScrollPane(listaUsuarios), BorderLayout.CENTER);

        JPanel panelBotonesIzq = new JPanel(new GridLayout(5, 1, 3, 3));
        JButton botonSolicitar = new JButton("Conectar");
        JButton botonBuscar = new JButton("Buscar usuario");
        botonAlfabetico = new JButton("Ordenar A-Z");
        JButton botonAmigosComun = new JButton("Amigos en común");
        JButton botonDesconectar = new JButton("Desconectar");
        panelBotonesIzq.add(botonSolicitar);
        panelBotonesIzq.add(botonBuscar);
        panelBotonesIzq.add(botonAlfabetico);
        panelBotonesIzq.add(botonAmigosComun);
        panelBotonesIzq.add(botonDesconectar);
        panelIzquierdo.add(panelBotonesIzq, BorderLayout.SOUTH);

        // --- Columna derecha: solicitudes pendientes (cola) ---
        JPanel panelDerecho = new JPanel(new BorderLayout(5, 5));
        modeloSolicitudes = new DefaultListModel<SolicitudConexion>();
        JList<SolicitudConexion> listaSolicitudes = new JList<SolicitudConexion>(modeloSolicitudes);
        panelDerecho.add(new JLabel("Solicitudes pendientes:"), BorderLayout.NORTH);
        panelDerecho.add(new JScrollPane(listaSolicitudes), BorderLayout.CENTER);

        JPanel panelBotonesDer = new JPanel();
        JButton botonAceptar = new JButton("Aceptar");
        JButton botonRechazar = new JButton("Rechazar");
        panelBotonesDer.add(botonAceptar);
        panelBotonesDer.add(botonRechazar);
        panelDerecho.add(panelBotonesDer, BorderLayout.SOUTH);

        panel.add(panelIzquierdo);
        panel.add(panelDerecho);

        // --- listeners ---
        botonSolicitar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                Usuario destino = listaUsuarios.getSelectedValue();
                if (destino == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this, "Selecciona un usuario del directorio.");
                    return;
                }
                if (destino.getId() == usuarioActual.getId()) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "No puedes enviarte una solicitud a ti mismo.");
                    return;
                }
                gestorConexiones.enviarSolicitud(usuarioActual, destino);
                gestorNotificaciones.enviarNotificacion(destino,
                        usuarioActual.getUsername() + " te envió una solicitud de conexión.");
                refrescarSolicitudes();
                JOptionPane.showMessageDialog(VentanaPrincipal.this, "Solicitud enviada a " + destino.getUsername());
            }
        });

        botonBuscar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                String username = JOptionPane.showInputDialog(VentanaPrincipal.this, "Nombre de usuario a buscar:");
                if (username == null || username.trim().isEmpty()) {
                    return;
                }
                Usuario encontrado = gestorUsuarios.buscarPorUsername(username.trim());
                if (encontrado == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this, "No se encontró ese usuario.");
                } else {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this, "Encontrado:\n" + encontrado);
                }
            }
        });

        // Botón de dos estados: ordena alfabéticamente, y si se presiona de nuevo, deshace el orden.
        botonAlfabetico.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                if (!directorioOrdenadoAlfabeticamente) {
                    Usuario[] todos = gestorUsuarios.listarTodos();
                    Ordenamiento.ordenarUsuariosPorNombre(todos);
                    modeloUsuarios.clear();
                    for (int i = 0; i < todos.length; i++) {
                        if (todos[i].getId() != usuarioActual.getId()) {
                            modeloUsuarios.addElement(todos[i]);
                        }
                    }
                    directorioOrdenadoAlfabeticamente = true;
                    botonAlfabetico.setText("Deshacer orden A-Z");
                } else {
                    refrescarDirectorio();
                    directorioOrdenadoAlfabeticamente = false;
                    botonAlfabetico.setText("Ordenar A-Z");
                }
            }
        });

        botonAmigosComun.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                Usuario otro = listaUsuarios.getSelectedValue();
                if (otro == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this, "Selecciona un usuario del directorio.");
                    return;
                }
                int[] idsComunes = gestorConexiones.amigosEnComun(usuarioActual, otro);
                if (idsComunes.length == 0) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this, "No tienen amigos en común.");
                    return;
                }
                StringBuilder sb = new StringBuilder("Amigos en común:\n");
                for (int i = 0; i < idsComunes.length; i++) {
                    Usuario u = gestorUsuarios.buscarPorId(idsComunes[i]);
                    if (u != null) {
                        sb.append("- ").append(u.getUsername()).append("\n");
                    }
                }
                JOptionPane.showMessageDialog(VentanaPrincipal.this, sb.toString());
            }
        });

        botonDesconectar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                Usuario otro = listaUsuarios.getSelectedValue();
                if (otro == null) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this, "Selecciona un usuario del directorio.");
                    return;
                }
                if (otro.getId() == usuarioActual.getId()) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "No puedes desconectarte de ti mismo.");
                    return;
                }
                if (!gestorConexiones.estanConectados(usuarioActual, otro)) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "No estás conectado con " + otro.getUsername() + ".");
                    return;
                }
                int confirmacion = JOptionPane.showConfirmDialog(VentanaPrincipal.this,
                        "¿Eliminar la conexión con " + otro.getUsername() + "?",
                        "Confirmar", JOptionPane.YES_NO_OPTION);
                if (confirmacion == JOptionPane.YES_OPTION) {
                    gestorConexiones.desconectar(usuarioActual, otro);
                    gestorNotificaciones.enviarNotificacion(otro,
                            usuarioActual.getUsername() + " eliminó la conexión contigo.");
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "Ya no estás conectado con " + otro.getUsername() + ".");
                }
            }
        });

        botonAceptar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                procesarSolicitud(true);
            }
        });

        botonRechazar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                procesarSolicitud(false);
            }
        });

        refrescarDirectorio();
        refrescarSolicitudes();
        return panel;
    }

    private void procesarSolicitud(boolean aceptar) {
        SolicitudConexion solicitud = gestorConexiones.procesarSiguienteSolicitud(aceptar);
        if (solicitud == null) {
            JOptionPane.showMessageDialog(this, "No hay solicitudes pendientes.");
            return;
        }
        if (aceptar) {
            // Solo se notifica a quien envió la solicitud; quien la acepta
            // ya ve la confirmación en pantalla, así que no necesita
            // además una notificación de su propia acción.
            gestorNotificaciones.enviarNotificacion(solicitud.getEmisor(),
                    solicitud.getReceptor().getUsername() + " aceptó tu solicitud de conexión.");
        }
        refrescarSolicitudes();
        refrescarNotificaciones();
    }

    private void refrescarDirectorio() {
        if (modeloUsuarios == null) {
            return;
        }
        modeloUsuarios.clear();
        Usuario[] todos = gestorUsuarios.listarTodos();
        for (int i = 0; i < todos.length; i++) {
            if (todos[i].getId() != usuarioActual.getId()) {
                modeloUsuarios.addElement(todos[i]);
            }
        }
    }

    private void refrescarSolicitudes() {
        if (modeloSolicitudes == null) {
            return;
        }
        modeloSolicitudes.clear();
        SolicitudConexion[] pendientes = gestorConexiones.listarSolicitudesPendientes();
        for (int i = 0; i < pendientes.length; i++) {
            modeloSolicitudes.addElement(pendientes[i]);
        }
    }

    // ---------------------------------------------------------------
    // TAB: NOTIFICACIONES (lista doblemente enlazada)
    // ---------------------------------------------------------------
    private JPanel crearPanelNotificaciones() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloNotificaciones = new DefaultListModel<Notificacion>();
        listaNotificaciones = new JList<Notificacion>(modeloNotificaciones);
        panel.add(new JScrollPane(listaNotificaciones), BorderLayout.CENTER);

        JButton botonMarcarLeida = new JButton("Marcar como leída");
        JButton botonEliminar = new JButton("Eliminar");
        JPanel panelBotones = new JPanel();
        panelBotones.add(botonMarcarLeida);
        panelBotones.add(botonEliminar);
        panel.add(panelBotones, BorderLayout.SOUTH);

        botonMarcarLeida.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                int indice = listaNotificaciones.getSelectedIndex();
                if (indice == -1) {
                    return;
                }
                gestorNotificaciones.marcarLeida(usuarioActual, indice);
                refrescarNotificaciones();
            }
        });

        botonEliminar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                int indice = listaNotificaciones.getSelectedIndex();
                if (indice == -1) {
                    return;
                }
                gestorNotificaciones.eliminar(usuarioActual, indice);
                refrescarNotificaciones();
            }
        });

        refrescarNotificaciones();
        return panel;
    }

    private void refrescarNotificaciones() {
        if (modeloNotificaciones == null) {
            return;
        }
        modeloNotificaciones.clear();
        Notificacion[] notificaciones = gestorNotificaciones.obtenerNotificaciones(usuarioActual);
        for (int i = 0; i < notificaciones.length; i++) {
            modeloNotificaciones.addElement(notificaciones[i]);
        }
    }

    // ---------------------------------------------------------------
    // TAB: SUGERENCIAS (lista circular)
    // ---------------------------------------------------------------
    private JPanel crearPanelSugerencias() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        etiquetaSugerencia = new JLabel("", SwingConstants.CENTER);
        etiquetaSugerencia.setFont(new Font("SansSerif", Font.PLAIN, 16));
        panel.add(etiquetaSugerencia, BorderLayout.CENTER);

        JButton botonAnterior = new JButton("◀ Anterior");
        JButton botonSiguiente = new JButton("Siguiente ▶");
        JButton botonConectar = new JButton("Conectar");

        JPanel panelBotones = new JPanel();
        panelBotones.add(botonAnterior);
        panelBotones.add(botonSiguiente);
        panel.add(panelBotones, BorderLayout.SOUTH);
        panel.add(botonConectar, BorderLayout.NORTH);

        botonAnterior.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                if (sugerencias != null && !sugerencias.estaVacia()) {
                    sugerencias.anterior();
                    actualizarEtiquetaSugerencia();
                }
            }
        });

        botonSiguiente.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                if (sugerencias != null && !sugerencias.estaVacia()) {
                    sugerencias.siguiente();
                    actualizarEtiquetaSugerencia();
                }
            }
        });

        botonConectar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evento) {
                if (sugerencias == null || sugerencias.estaVacia()) {
                    return;
                }
                Usuario destino = sugerencias.verActual();
                gestorConexiones.enviarSolicitud(usuarioActual, destino);
                gestorNotificaciones.enviarNotificacion(destino,
                        usuarioActual.getUsername() + " te envió una solicitud de conexión.");
                refrescarSolicitudes();
                JOptionPane.showMessageDialog(VentanaPrincipal.this, "Solicitud enviada a " + destino.getUsername());
            }
        });

        actualizarEtiquetaSugerencia();
        return panel;
    }

    private void actualizarEtiquetaSugerencia() {
        if (etiquetaSugerencia == null) {
            return;
        }
        if (sugerencias == null || sugerencias.estaVacia()) {
            etiquetaSugerencia.setText("No hay más usuarios para sugerir.");
        } else {
            etiquetaSugerencia.setText("<html><center>Perfil sugerido:<br><b>"
                    + sugerencias.verActual() + "</b></center></html>");
        }
    }
}