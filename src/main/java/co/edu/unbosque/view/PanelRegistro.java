package co.edu.unbosque.view;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class PanelRegistro extends JPanel {
	private JTextField cedulaField;
	private JTextField nombreField;
	private JTextField correoField;
	private JPasswordField passwordField;
	private PersonalButton RegistroButton;
	private PersonalButton atrasButton;
	private JComboBox<String> rolCombo;
	private JLabel avisoLabel;

	public PanelRegistro() {
		super(new BorderLayout());
		atrasButton = new PersonalButton("Atrás", false);
		add(Tema.encabezado(atrasButton, "Registrar funcionario", null), BorderLayout.NORTH);

		TransparentPanel tarjeta = new TransparentPanel();
		tarjeta.setLayout(new GridBagLayout());
		cedulaField = new JTextField(18);
		passwordField = new JPasswordField(18);
		passwordField.putClientProperty("JComponent.showRevealButton", true);
		nombreField = new JTextField(18);
		correoField = new JTextField(18);
		correoField.putClientProperty("JTextField.placeholderText", "nombre@correo.com");
		rolCombo = new JComboBox<>(new String[] {"Funcionario", "Administrador"});
		avisoLabel = Tema.subtitulo(" ");

		GridBagConstraints c = new GridBagConstraints();
		c.gridy = 0;
		c.gridwidth = 2;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.insets = new Insets(0, 0, 10, 0);
		tarjeta.add(avisoLabel, c);
		Tema.filaFormulario(tarjeta, 1, "Cédula", cedulaField);
		Tema.filaFormulario(tarjeta, 2, "Contraseña", passwordField);
		Tema.filaFormulario(tarjeta, 3, "Nombre", nombreField);
		Tema.filaFormulario(tarjeta, 4, "Correo", correoField);
		Tema.filaFormulario(tarjeta, 5, "Rol", rolCombo);

		RegistroButton = new PersonalButton("Registrar");
		c.gridy = 6;
		c.insets = new Insets(16, 0, 0, 0);
		tarjeta.add(RegistroButton, c);

		add(Tema.centrado(tarjeta, 420), BorderLayout.CENTER);
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Tema.pintarFondo(g, this);
	}

	/**
	 * Prepara el formulario vacío. La primera cuenta del sistema siempre es de administrador,
	 * así que en ese caso el rol queda fijo.
	 */
	public void preparar(boolean primeraCuenta) {
		for (JTextField campo : new JTextField[] {cedulaField, passwordField, nombreField, correoField}) {
			campo.setText("");
		}
		rolCombo.setSelectedIndex(primeraCuenta ? 1 : 0);
		rolCombo.setEnabled(!primeraCuenta);
		avisoLabel.setText(primeraCuenta
				? "Esta es la primera cuenta: será la del administrador."
				: "Solo los administradores pueden registrar y eliminar cuentas.");
	}

	public boolean esAdministrador() {
		return rolCombo.getSelectedIndex() == 1;
	}

	public PersonalButton getRegistroButton() {
		return RegistroButton;
	}

	public PersonalButton getAtrasButton() {
		return atrasButton;
	}

	public String getCedula() {
		return cedulaField.getText();
	}

	public String getPassword() {
		return new String(passwordField.getPassword());
	}

	public String getNombre() {
		return nombreField.getText();
	}

	public String getCorreo() {
		return correoField.getText();
	}
}
