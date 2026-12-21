package gui;
//ANIMOLTO: Progress GUI by ViveTheJoestar
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import cmd.CharaData;

public class Progress {
	static void run(CharaData[] cd, File[] dirs, File[] srcFiles, String[] boneNames, String[] charaNames, Color bg, Color fg, Image iconImg, Toolkit tk, boolean be) {
		//Change progress bar settings (must be done before declaration)
	    UIManager.put("ProgressBar.background", Color.WHITE);
	    UIManager.put("ProgressBar.foreground", Color.GREEN);
	    UIManager.put("ProgressBar.selectionBackground", Color.BLACK);
	    UIManager.put("ProgressBar.selectionForeground", Color.BLACK);
		Box barBox = Box.createHorizontalBox(), lblBox = Box.createHorizontalBox();
		Dimension barSize = new Dimension(256,32), minSize = new Dimension(732, 244);
		JFrame frame = new JFrame(Program.WINDOW_TITLE);
		JLabel label = new JLabel();
		JPanel panel = new JPanel();
		JProgressBar bar = new JProgressBar();
		//Set components
		bar.setValue(0);
		bar.setStringPainted(true);
		bar.setBorderPainted(true);
		bar.setFont(Program.BTN_FONT);
		bar.setMinimumSize(barSize);
		bar.setMaximumSize(barSize);
		bar.setPreferredSize(barSize);
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setFont(Program.BTN_FONT);
		label.setForeground(fg);
		panel.setBackground(bg);
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		//Add & set components
		barBox.add(Box.createHorizontalGlue());
		barBox.add(bar);
		barBox.add(Box.createHorizontalGlue());
		lblBox.add(Box.createHorizontalGlue());
		lblBox.add(label);
		lblBox.add(Box.createHorizontalGlue());
		panel.add(Box.createVerticalGlue());
		panel.add(lblBox);
		panel.add(new JLabel(" "));
		panel.add(barBox);
		panel.add(Box.createVerticalGlue());
		frame.add(panel);
		//Set frame properties
		frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		frame.setIconImage(iconImg);
		frame.setMinimumSize(minSize);
		frame.setLocationRelativeTo(null);
		frame.setTitle(Program.WINDOW_TITLE + " - Progress");
		frame.setVisible(true);
		//Set background worker
		SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
			@Override
			protected Void doInBackground() throws Exception {
				String msg = Program.bgWork(cd, dirs, srcFiles, boneNames, charaNames, bar, label, tk, be);
				JOptionPane.showMessageDialog(null, Program.HTML_START + msg + Program.HTML_END, Program.WINDOW_TITLE, JOptionPane.INFORMATION_MESSAGE);
				frame.dispose();
				return null;
			}
		};
		worker.execute();
		//Set window listener
		frame.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				String msg = "Aborting the ANM/CMA adjustment process... is this OK?";
				int result = JOptionPane.showConfirmDialog(null, msg, "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
				if (result == JOptionPane.YES_OPTION) System.exit(-1);
			}
		});
	}
}