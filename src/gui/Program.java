package gui;
//ANIMOLTO: Main GUI by ViveTheJoestar
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.io.File;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.lang.Runnable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import cmd.CharaAnm;
import cmd.CharaCma;
import cmd.CharaData;
import cmd.CharaPak;
import cmd.Main;
import cmd.ValueHandler;

public class Program {
	static final int[] CHARA_IDS = {-1, -1};
	static final Font BOX_FONT = new Font("Tahoma", Font.PLAIN, 14);
	static final Font BTN_FONT = new Font("Tahoma", Font.BOLD, 28);
	static final Font LBL_FONT = new Font("Tahoma", Font.BOLD, 14);
	static final Font TF_FONT = new Font("Tahoma", Font.ITALIC, 12);
	static final String HTML_START = "<html><div style='font-size: 14px; font-style: italic; text-align: center;'>";
	static final String HTML_END = "</div></html>";
	static final String WINDOW_TITLE = "ANIMOLTO v4.0";
	private static File currDir;
	
	public static void launch(String[] boneNames, String[] charaNames) {
		Toolkit tk = Toolkit.getDefaultToolkit();
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			run(boneNames, charaNames, tk);
		}
		catch (Exception e) {
			errorDialog(e, tk);
		}
	}
	static String bgWork(CharaData[] cd, File[] dirs, File[] sfs, String[] bArr, String[] cArr, JProgressBar pb, JLabel l, Toolkit tk, boolean be) throws IOException {
		long start = System.currentTimeMillis();
		CharaPak[] paks = new CharaPak[2];
		for (int pakCnt = 0; pakCnt < paks.length; pakCnt++) {
			if (dirs[pakCnt] != null)
				paks[pakCnt] = new CharaPak(dirs[pakCnt]);
		}
		String logDateTime = new SimpleDateFormat(Main.DT_FORMAT).format(new Date());
		new File("./log/").mkdir();
		File log = new File("./log/animolto-" + logDateTime + ".log");
		FileWriter fw = new FileWriter(log);
		String out = "";
		float dstColVal = paks[0] != null ? paks[0].getCollisionX() : cd[0].getColX(CHARA_IDS[0]);
		float srcColVal = paks[1] != null ? paks[1].getCollisionX() : cd[0].getColX(CHARA_IDS[1]);
		float coefficient = dstColVal / srcColVal;
		int fileCnt = 0, numEditedFiles = sfs.length;
		pb.setMaximum(numEditedFiles);
		for (File sf: sfs) {
			String dateTime = new SimpleDateFormat(Main.DT_FORMAT).format(new Date());
			String name = "[" + dateTime + ": " + sf.getName() + "]";
			out += name + "\n";
			String nameLower = sf.getName().toLowerCase();
			if (nameLower.endsWith(".anm")) {
				CharaAnm anm = new CharaAnm(sf, be);
				if (anm.isValid()) {
					int[] boneIds = anm.getTranslationBoneIds();
					for (int boneId: boneIds) {
						if (boneId != 0) {
							l.setText(HTML_START + "Working on:<br>" + sf.getAbsolutePath() + HTML_END);
							CharaAnm newAnm = new CharaAnm(sf, be);
							float[] srcXyz = paks[0] != null ? 
							paks[0].getPositions(boneId) : ValueHandler.getValArray(cd[0].getBoneDataFromId(boneId, CHARA_IDS[0]), be);
							float[] dstXyz = paks[1] != null ?
							paks[1].getPositions(boneId) : ValueHandler.getValArray(cd[0].getBoneDataFromId(boneId, CHARA_IDS[1]), be);
							String anmResult = newAnm.writeNewCoordinates(coefficient, srcXyz, dstXyz, bArr[boneId], boneId);
							out += anmResult;
							if (!anmResult.equals("")) pb.setValue(++fileCnt);
						}
					}
				}
				else pb.setMaximum(--numEditedFiles);
			}
			else if (nameLower.endsWith(".cma")) {
				CharaCma cma = new CharaCma(sf, be);
				if (cma.isValid()) {
					String cmaResult = cma.writeNewOrdinates(coefficient);
					out += cmaResult;
					pb.setValue(++fileCnt);
				}
				else pb.setMaximum(--numEditedFiles);
			}
		}
		fw.write(out);
		fw.close();
		long end = System.currentTimeMillis();
		tk.beep();
		String timeStr = String.format("%.3f", (end - start) / 1000.0);
		String msg = numEditedFiles + " asset files adjusted in " + timeStr + " seconds<br>";
		if (paks[0] == null || paks[1] == null) {
			msg += "with preset values from ";
			for (int charaCnt = 0; charaCnt < CHARA_IDS.length; charaCnt++) {
				if (charaCnt == 1) msg += " and ";
				msg += cArr[CHARA_IDS[charaCnt]];
			}
		}
		msg += "!<br>Check " + log + " for detailed information.";
		return msg;
	}
	private static File getFilefromChooser(JFrame frame, String lblText, Toolkit tk, boolean isFolder) {
		JFileChooser fc = new JFileChooser();
		FileNameExtensionFilter filter = new FileNameExtensionFilter("Character Costume File (.pak)", "pak");
		if (!isFolder) {
			fc.setAcceptAllFileFilterUsed(false);
			fc.setFileFilter(filter);
			fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
		}
		else fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		fc.setDialogTitle("Open " + lblText + "...");
		if (currDir != null) fc.setCurrentDirectory(currDir);
		int result = -1;
		while (result == -1) {
			result = fc.showOpenDialog(frame);
			if (result == JFileChooser.APPROVE_OPTION) {
				File dir = fc.getSelectedFile();
				currDir = dir;
				if (!isFolder) {
					if (dir.isFile() && dir.getName().toLowerCase().endsWith(".pak")) return dir;
					else {
						result = -1;
						errorDialog("Chosen directory is NOT a valid DBZ BT2 or DBZ BT3 costume PAK file!", tk);
					}
				}
				return dir;
			}
		}
		return null;
	}
	private static JTextField getTextField(Dimension fieldSize, String lblText) {
		JTextField tf = new JTextField();
		String placeholder = "Enter path to " + lblText + ", or click the [+] button...";
		tf.setForeground(Color.GRAY);
		tf.setFont(TF_FONT);
		tf.setMinimumSize(fieldSize);
		tf.setMaximumSize(fieldSize);
		tf.setPreferredSize(fieldSize);
		tf.setText(placeholder);
		//Add focus listener
		tf.addFocusListener(new FocusListener() {
			@Override
			public void focusGained(FocusEvent e) {
				if (tf.getText().equals(placeholder)) {
					tf.setForeground(Color.BLACK);
					tf.setText("");
				}
			}
			@Override
			public void focusLost(FocusEvent e) {
				if (tf.getText().isEmpty()) {
					tf.setForeground(Color.GRAY);
					tf.setText(placeholder);
				}
			}	
		});
		return tf;
	}
	private static void errorBeep(Toolkit tk) {
		if (System.getProperty("os.name").contains("Win")) {
			Runnable sndThread = (Runnable) tk.getDesktopProperty("win.sound.exclamation");
			if (sndThread != null) sndThread.run();
		}
	}
	private static void errorDialog(Exception e, Toolkit tk) {
		String errMsg = e.getClass().getSimpleName() + ": " + e.getMessage() + "\n";
		StackTraceElement[] stackTraceArr = e.getStackTrace();
		for (StackTraceElement ste: stackTraceArr) {
			String line = ste.toString().replace("[", "").replace("]", "");
			if (line.startsWith("gui") || line.startsWith("cmd")) errMsg += line + "\n";
		}
		errorBeep(tk);
		JOptionPane.showMessageDialog(null, errMsg, WINDOW_TITLE, JOptionPane.ERROR_MESSAGE);
	}
	private static void errorDialog(String errMsg, Toolkit tk) {
		errorBeep(tk);
		JOptionPane.showMessageDialog(null, errMsg, WINDOW_TITLE, JOptionPane.ERROR_MESSAGE);
	}
	private static void run(String[] boneNames, String[] charaNames, Toolkit tk) throws IOException {
		String[] lblTxt = { "Target Costume PAK", "Source Costume PAK", "Src. ANM/CMA Folder" };
		String[] lblTooltips = {
			"A costume file from the character subject to the ANM scaling.",
			"A costume file from the character whose animations will be resized.",
			"A folder containing the animations or cameras that will be resized."
		};
		final boolean[] checkStates = new boolean[2], bigEndian = new boolean[1];
		final CharaData[] cd = { new CharaData() };
		final File[] dirs = new File[lblTxt.length];
		//Set components
		Box btnBox = Box.createHorizontalBox(), endianBox = Box.createHorizontalBox();
		Box[] boxes = new Box[lblTxt.length], chkBoxes = new Box[2];
		Color bgColor = new Color(34, 31, 30);
		Color btnColor = new Color(202, 87, 87);
		Color[] lblColors = { new Color(109, 103, 202), new Color(117, 202, 135), new Color(146, 152, 53) };
		Dimension btnSize = new Dimension(64, 32), fieldSize = new Dimension(384, 32);
		Dimension labelSize = new Dimension(160, 32), minSize = new Dimension(768, 488);
		Image iconImg = tk.getImage(ClassLoader.getSystemResource("img/icon.png"));
		Image iconImgSmall = iconImg.getScaledInstance(64, 64, Image.SCALE_SMOOTH);
		JButton applyBtn = new JButton("Adjust Assets (ANM/CMA)");
		JButton[] openBtns = new JButton[lblTxt.length];
		JCheckBox endianChk = new JCheckBox("Wii Mode (Manual)");
		JCheckBox[] charaChks = new JCheckBox[2];
		JFrame frame = new JFrame(WINDOW_TITLE);
		JLabel[] labels = new JLabel[lblTxt.length];
		JPanel panel = new JPanel();
		JTextField[] fields = new JTextField[lblTxt.length];
		//Set component properties
		applyBtn.setBackground(btnColor);
		applyBtn.setContentAreaFilled(false);
		applyBtn.setForeground(Color.WHITE);
		applyBtn.setFont(BTN_FONT);
		applyBtn.setIcon(new ImageIcon(iconImgSmall));
		applyBtn.setOpaque(true);
		endianBox.setVisible(false);
		endianChk.setBackground(bgColor);
		endianChk.setFont(LBL_FONT);
		endianChk.setForeground(btnColor);
		endianChk.setToolTipText(HTML_START + "This option had to be added because the byte order (endian)<br>"
		+ "for ANM files cannot currently be detected automatically." + HTML_END);
		panel.setBackground(bgColor);
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		//Add & set components (and their listeners)
		panel.add(Box.createVerticalGlue());
		endianChk.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				bigEndian[0] = endianChk.isSelected();
			}
		});
		for (int chkCnt = 0; chkCnt < charaChks.length; chkCnt++) {
			final int index = chkCnt;
			charaChks[chkCnt] = new JCheckBox("Retrieve from Preset Character");
			charaChks[chkCnt].setBackground(bgColor);
			charaChks[chkCnt].setFont(LBL_FONT);
			charaChks[chkCnt].setForeground(btnColor);
			charaChks[chkCnt].setToolTipText(HTML_START + "Loads the X collision and bone coordinates<br>"
			+ "required for the animation adjustments<br>from a character of the Budokai Tenkaichi 3 roster." + HTML_END);
			charaChks[chkCnt].addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					checkStates[index] = charaChks[index].isSelected();
					fields[index].setEnabled(!checkStates[index]);
					String lblTxt = labels[index].getText();
					lblTxt = checkStates[index] ? lblTxt.replace("Costume PAK", "Character") : lblTxt.replace("Character", "Costume PAK");
					labels[index].setText(lblTxt);
					String charaName = CHARA_IDS[index] == -1 ? "Unspecified" : charaNames[CHARA_IDS[index]];
					String fieldTxt = checkStates[index] ? charaName : "Enter path to " + lblTxt + ", or click the [+] button...";
					fields[index].setText(fieldTxt);
					endianBox.setVisible(checkStates[0] || checkStates[1]);
				}
			});
		}
		for (int lblCnt = 0; lblCnt < lblTxt.length; lblCnt++) {
			final int index = lblCnt;
			fields[lblCnt] = getTextField(fieldSize, lblTxt[lblCnt]);
			fields[lblCnt].setTransferHandler(new TransferHandler() {
				@Override
				public boolean canImport(TransferHandler.TransferSupport ts) {
					return ts.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
				}
				@Override
				@SuppressWarnings("unchecked")
				public boolean importData(TransferHandler.TransferSupport ts) {
					if (!canImport(ts)) return false;
					try {
						List<File> files = (List<File>) ts.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
						File dir = files.get(0);
						boolean containsFile = dir.isFile() && dir.getName().toLowerCase().endsWith(".pak") && index < 2;
						boolean containsFolder = dir.isDirectory() && index == 2;
						boolean unchecked = false;
						if (index < 2) {
							if (!checkStates[index]) unchecked = true;
						}
						if ((containsFile || containsFolder) && unchecked) {
							fields[index].setForeground(Color.BLACK);
							fields[index].setText(dir.getAbsolutePath());
						}
					}
					catch (Exception e) {
						return false;
					}
					return true;
				}
			});
			labels[lblCnt] = new JLabel(lblTxt[lblCnt]);
			labels[lblCnt].setAlignmentX(JLabel.RIGHT_ALIGNMENT);
			labels[lblCnt].setForeground(lblColors[lblCnt]);
			labels[lblCnt].setFont(LBL_FONT);
			labels[lblCnt].setHorizontalAlignment(JLabel.RIGHT);
			labels[lblCnt].setMinimumSize(labelSize);
			labels[lblCnt].setMaximumSize(labelSize);
			labels[lblCnt].setPreferredSize(labelSize);
			labels[lblCnt].setToolTipText(HTML_START + lblTooltips[lblCnt] + HTML_END);
			openBtns[lblCnt] = new JButton(" + ");
			openBtns[lblCnt].setBackground(lblColors[lblCnt]);
			openBtns[lblCnt].setContentAreaFilled(false);
			openBtns[lblCnt].setForeground(Color.WHITE);
			openBtns[lblCnt].setFont(LBL_FONT);
			openBtns[lblCnt].setMinimumSize(btnSize);
			openBtns[lblCnt].setMaximumSize(btnSize);
			openBtns[lblCnt].setPreferredSize(btnSize);
			openBtns[lblCnt].setOpaque(true);
			openBtns[lblCnt].addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent ae) {
					boolean unchecked = false;
					boolean isFolder = lblTxt[index].contains("Folder");
					if (!isFolder) {
						if (!checkStates[index]) unchecked = true;
					}
					else unchecked = true;
					if (unchecked) {
						dirs[index] = getFilefromChooser(frame, lblTxt[index], tk, isFolder);
						if (dirs[index] != null) {
							fields[index].setBackground(Color.LIGHT_GRAY);
							fields[index].setEditable(false);
							fields[index].setForeground(Color.GRAY);
							fields[index].setText(dirs[index].getAbsolutePath());
						}
						else {
							fields[index].setBackground(Color.WHITE);
							fields[index].setEditable(true);
							fields[index].setForeground(Color.BLACK);
							fields[index].setText("");
						}
					}
					else CharaSel.run(fields, charaNames, index, bgColor, lblColors[index], btnColor, Color.WHITE, iconImg, tk);
				}
			});
			boxes[lblCnt] = Box.createHorizontalBox();
			boxes[lblCnt].add(labels[lblCnt]);
			boxes[lblCnt].add(Box.createHorizontalStrut(16));
			boxes[lblCnt].add(fields[lblCnt]);
			boxes[lblCnt].add(Box.createHorizontalStrut(16));
			boxes[lblCnt].add(openBtns[lblCnt]);
			panel.add(boxes[lblCnt]);
			if (lblCnt < 2) {
				chkBoxes[lblCnt] = Box.createHorizontalBox();
				chkBoxes[lblCnt].add(Box.createHorizontalGlue());
				chkBoxes[lblCnt].add(charaChks[lblCnt]);
				chkBoxes[lblCnt].add(Box.createHorizontalGlue());
				panel.add(chkBoxes[lblCnt]);
				panel.add(new JLabel(" "));
			}
		}
		applyBtn.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent ae) {
				try {
					String errMsg = "";
					for (int lblCnt = 0; lblCnt < lblTxt.length; lblCnt++) {
						boolean isFolder = lblTxt[lblCnt].contains("Folder");
						boolean enteredPath = !fields[lblCnt].getBackground().equals(Color.LIGHT_GRAY), unchecked = false;
						if (lblCnt < 2) {
							if (!checkStates[lblCnt]) unchecked = true;
						}
						//Check for manually entered paths and turn them to directories/files
						if (enteredPath && unchecked)
							dirs[lblCnt] = new File(fields[lblCnt].getText());
						if (dirs[lblCnt] != null) {
							//Validate paths regardless of how they were entered
							if (isFolder) {
								if (!dirs[lblCnt].isDirectory()) {
									errMsg += lblTxt[lblCnt] + " does NOT point to a directory!\n";
									dirs[lblCnt] = null;
								}
							}
							else if (!dirs[lblCnt].isFile() && unchecked) {
								errMsg += lblTxt[lblCnt] + " does NOT point to a file!\n";
								dirs[lblCnt] = null;
							}
							//Validate file contents
							if (!isFolder && unchecked) {
								if (dirs[lblCnt] != null) {
									CharaPak tmpPak = new CharaPak(dirs[lblCnt]);
									if (!tmpPak.isValid()) {
										errMsg += lblTxt[lblCnt] + " has invalid PAK contents!\n";
										dirs[lblCnt] = null;
									}
								}
							}
						}
						else {
							String currLblTxt = labels[lblCnt].getText();
							if (lblCnt < 2) {
								if (!unchecked) {
									if (CHARA_IDS[lblCnt] == -1)
										errMsg += currLblTxt + " is NOT specified!\n";
								}
								else errMsg += currLblTxt + " is MISSING!\n";
							}
							else errMsg += currLblTxt + " is MISSING!\n";
						}
					}
					//Proceed with actual operations once all directories are valid
					if (!errMsg.equals("")) errorDialog(errMsg, tk);
					else {
						File[] srcFiles = dirs[2].listFiles(new FilenameFilter() {
							@Override
							public boolean accept(File dir, String name) {
								String nameLower = name.toLowerCase();
								if (nameLower.endsWith(".anm") && !nameLower.contains("enemy")) {
									try {
										File anmFile = new File(dir.getAbsolutePath() + File.separator + name);
										CharaAnm anm = new CharaAnm(anmFile, bigEndian[0]);
										return anm.isValid();
									} 
									catch (IOException e) {
										errorDialog(e, tk);
									}	
								}
								else if (nameLower.endsWith(".cma")) {
									try {
										File cmaFile = new File(dir.getAbsolutePath() + File.separator + name);
										CharaCma cma = new CharaCma(cmaFile, bigEndian[0]);
										return cma.isValid();
									} 
									catch (IOException e) {
										errorDialog(e, tk);
									}	
								}
								return false;
							}
						});
						if (srcFiles == null) {
							errMsg = "Directory is invalid, so no asset files (ANM/CMA) were found!";
							errorDialog(errMsg, tk);
							return;
						}
						if (srcFiles.length == 0) {
							errMsg = "No asset files (ANM/CMA) were found, so there is nothing to adjust.";
							tk.beep();
							JOptionPane.showMessageDialog(null, errMsg, WINDOW_TITLE, JOptionPane.WARNING_MESSAGE);
							return;
						}
						Progress.run(cd, dirs, srcFiles, boneNames, charaNames, bgColor, btnColor, iconImg, tk, bigEndian[0]);
					}
				}
				catch (Exception e) {
					errorDialog(e, tk);
				}
			}
		});
		btnBox.add(Box.createHorizontalGlue());
		btnBox.add(applyBtn);
		btnBox.add(Box.createHorizontalGlue());
		endianBox.add(Box.createHorizontalGlue());
		endianBox.add(endianChk);
		endianBox.add(Box.createHorizontalGlue());
		panel.add(endianBox);
		panel.add(new JLabel(" "));
		panel.add(btnBox);
		panel.add(Box.createVerticalGlue());
		frame.add(panel);
		//Set frame properties
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setIconImage(iconImg);
		frame.setMinimumSize(minSize);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
}