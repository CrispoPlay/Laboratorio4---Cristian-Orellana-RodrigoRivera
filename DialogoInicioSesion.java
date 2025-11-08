import javax.swing.*;
import java.awt.*;

public class DialogoInicioSesion extends JDialog {
    private JTextField campoNombre;
    private JTextField campoCorreo;
    private JRadioButton radioAdmin;
    private JRadioButton radioEditor;
    private Usuario usuarioSeleccionado;
    private boolean confirmado = false;

    public DialogoInicioSesion(Frame owner) {
        super(owner, "Inicio de sesión", true);
        construirUI();
        pack();
        setLocationRelativeTo(owner);
    }

    private void construirUI() {
        setLayout(new BorderLayout(10,10));
        JPanel panelCampos = new JPanel(new GridBagLayout());
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0;

        panelCampos.add(new JLabel("👤 Nombre:"), gbc);
        gbc.gridx = 1; campoNombre = new JTextField(18); panelCampos.add(campoNombre, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panelCampos.add(new JLabel("✉ Correo:"), gbc);
        gbc.gridx = 1; campoCorreo = new JTextField(18); panelCampos.add(campoCorreo, gbc);

        gbc.gridx = 0; gbc.gridy++;
        panelCampos.add(new JLabel("Rol:"), gbc);
        gbc.gridx = 1;
        radioAdmin = new JRadioButton("Administrador");
        radioEditor = new JRadioButton("Editor");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(radioAdmin); grupo.add(radioEditor);
        JPanel roles = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        roles.add(new JLabel("🛡️"));
        roles.add(radioAdmin);
        roles.add(new JLabel("🖊️"));
        roles.add(radioEditor);
        panelCampos.add(roles, gbc);

        add(panelCampos, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnAceptar = new JButton("Ingresar");
        JButton btnCancelar = new JButton("Cancelar");
        acciones.add(btnCancelar);
        acciones.add(btnAceptar);
        add(acciones, BorderLayout.SOUTH);

        btnAceptar.addActionListener(e -> onAceptar());
        btnCancelar.addActionListener(e -> { confirmado = false; dispose(); });
    }

    private void onAceptar() {
        String nombre = campoNombre.getText().trim();
        String correo = campoCorreo.getText().trim();
        if (nombre.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese nombre"); return; }
        if (correo.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese correo"); return; }
        if (!radioAdmin.isSelected() && !radioEditor.isSelected()) {
            JOptionPane.showMessageDialog(this, "Seleccione un rol"); return;
        }
        if (radioAdmin.isSelected()) usuarioSeleccionado = new Administrador(nombre, correo);
        else usuarioSeleccionado = new Editor(nombre, correo);
        confirmado = true;
        dispose();
    }

    public boolean fueConfirmado() { return confirmado; }
    public Usuario getUsuarioSeleccionado() { return usuarioSeleccionado; }
}
