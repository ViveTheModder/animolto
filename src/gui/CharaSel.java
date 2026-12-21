package gui;
//ANIMOLTO: Character Select GUI by ViveTheJoestar
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class CharaSel {
	static void run(JTextField[] fields, String[] charaNames, int charaIdx, Color bg, Color fg, Color btnBg, Color btnFg, Image iconImg, Toolkit tk) {
		//Set components
		Box[] boxes = new Box[3];
		for (int boxCnt = 0; boxCnt < boxes.length; boxCnt++)
			boxes[boxCnt] = Box.createHorizontalBox();
		Dimension cboxSize = new Dimension(320, 32), minSize = new Dimension(488, 488);
		JButton confirm = new JButton("Confirm");
		JComboBox<String> charaCbox = new JComboBox<String>(charaNames);
		JFrame frame = new JFrame(Program.WINDOW_TITLE + " - Character Select");
		JLabel charaLbl = new JLabel("Character Select");
		JPanel panel = new JPanel();
		//Set component properties
		((JLabel) charaCbox.getRenderer()).setHorizontalAlignment(JLabel.CENTER);
		if (Program.CHARA_IDS[charaIdx] != -1) charaCbox.setSelectedIndex(Program.CHARA_IDS[charaIdx]);
		charaCbox.setFont(Program.BOX_FONT);
		charaCbox.setMinimumSize(cboxSize);
		charaCbox.setMaximumSize(cboxSize);
		charaCbox.setPreferredSize(cboxSize);
		confirm.setBackground(btnBg);
		confirm.setContentAreaFilled(false);
		confirm.setForeground(Color.WHITE);
		confirm.setFont(Program.BTN_FONT);
		confirm.setOpaque(true);
		charaLbl.setAlignmentX(JLabel.RIGHT_ALIGNMENT);
		charaLbl.setForeground(fg);
		charaLbl.setFont(Program.BTN_FONT);
		charaLbl.setHorizontalAlignment(JLabel.RIGHT);
		panel.setBackground(bg);
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		//Add & set components
		for (Box b: boxes) b.add(Box.createHorizontalGlue());
		boxes[0].add(charaLbl);
		boxes[1].add(charaCbox);
		boxes[2].add(confirm);
		for (Box b: boxes) b.add(Box.createHorizontalGlue());
		panel.add(Box.createVerticalGlue());
		for (Box b: boxes) {
			panel.add(b);
			panel.add(new JLabel(" "));
		}
		panel.add(Box.createVerticalGlue());
		frame.add(panel);
		//Add action listener
		confirm.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Program.CHARA_IDS[charaIdx] = charaCbox.getSelectedIndex();
				fields[charaIdx].setText(charaNames[Program.CHARA_IDS[charaIdx]]);
				frame.dispose();
			}
		});
		//Set frame properties
		frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		frame.setIconImage(iconImg);
		frame.setMinimumSize(minSize);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
}