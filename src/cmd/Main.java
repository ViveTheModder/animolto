package cmd;
//ANIMOLTO by ViveTheJoestar
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.text.SimpleDateFormat;
import java.util.Date;
import gui.Program;

public class Main {
	public static final String DT_FORMAT = "yyyy-MM-dd-hh-mm-ss";
	//NOTE: This method assumes that the CSV starts with a header and ends with a new line (or empty row). It will not work as intended otherwise.
	private static String[] getRows(File csv) throws IOException {
		int endOfHeader = 0, rowCnt = 0;
		RandomAccessFile raf = new RandomAccessFile(csv, "r");
		byte[] csvBytes = new byte[(int) raf.length()];
		raf.readFully(csvBytes);
		for (int pos = 0; pos < csvBytes.length; pos++) {
			if (csvBytes[pos] == 0x0A) {
				if (rowCnt == 0) endOfHeader = pos;
				rowCnt++;
			}
		}
		String[] rows = new String[rowCnt - 1];
		rowCnt = 0;
		int next = endOfHeader + 1, prev = endOfHeader + 1;
		for (int pos = endOfHeader + 1; pos < csvBytes.length; pos++) {
			if (csvBytes[pos] == 0x0A) {
				prev = next;
				next = pos;
				byte[] rowBytes = new byte[next - prev];
				next++;
				System.arraycopy(csvBytes, prev, rowBytes, 0, rowBytes.length);
				String tmpStr = new String(rowBytes);
				//Skip comma if present
				int commaIdx = tmpStr.indexOf(",");
				if (commaIdx > 0) rows[rowCnt] = tmpStr.substring(commaIdx + 1);
				else rows[rowCnt] = new String(rowBytes);
				//Remove newline
				rows[rowCnt] = rows[rowCnt].substring(0, rows[rowCnt].length() - 1);
				rowCnt++;
			}
		}
		raf.close();
		return rows;
	}
	public static void main(String[] args) throws IOException {
		File boneCsv = new File("./res/bone-ids.csv"), charaCsv = new File("./res/chara-names.csv");
		String[] boneNames = getRows(boneCsv), charaNames = getRows(charaCsv), dirTypes = { "Target", "Source" };
		if (boneNames == null || charaNames == null) {
			System.out.println("ERROR: No character and/or bone names were found!");
			System.exit(1);
		}
		String charaNameStart = charaNames[0], charaNameEnd = charaNames[charaNames.length - 1];
		String helpText = "USAGE: java -jar animolto.jar arg0 arg1 arg2\n"
		+ "* arg0: tgt-chara-id OR \"path/to/tgt/mdl/pak\"\n* arg1: src-tgt-id OR \"path/to/src/mdl/pak\"\n"
		+ "* arg2: \"path/to/folder/with/src/anms/or/cmas\"\n";
		helpText += "arg0 and arg1 must range from 0 [" +  charaNameStart + "] to " + (charaNames.length - 1) + " [" + charaNameEnd + "].";
		if (args.length > 0) {
			if (args[0].equals("-h")) {
				System.out.println(helpText);
				System.exit(0);
			}
		}
		if (args.length > 2) {
			boolean bigEndian = false;
			float[] colVals = { 1 , 1 }, dstXyz = null, srcXyz = null;
			int numEditedFiles = 0;
			int[] charaIds = new int[2];
			File[] srcRefs = null, files = new File[3];
			CharaAnm[] anms = null;
			CharaCma[] cmas = null;
			CharaPak[] paks = new CharaPak[2];
			CharaData cd = null;
			long start = System.currentTimeMillis();
			for (int fileCnt = 0; fileCnt < files.length; fileCnt++) {
				files[fileCnt] = new File(args[fileCnt].replace("?", ""));
				if (files[fileCnt].isFile()) {
					String name = files[fileCnt].getName().toLowerCase();
					boolean matchCostumeName = name.matches("[a-z0-9_]+_\\dp.pak") || name.matches("[a-z0-9_]+_\\dp_dmg.pak");
					if (matchCostumeName) {
						int pakIdx = (fileCnt + 1) / paks.length;
						paks[pakIdx] = new CharaPak(files[fileCnt]);
						if (!paks[pakIdx].isValid()) {
							System.out.println("ERROR: " + files[fileCnt] + " is NOT a valid DBZ BT2 or DBZ BT3 costume PAK file!");
							System.exit(2);
						}
						colVals[pakIdx] = paks[pakIdx].getCollisionX();
					}
				}
				else if (files[fileCnt].isDirectory()) {
					if (fileCnt == 2 && paks[1] != null) bigEndian = paks[1].isInBigEndian();
					srcRefs = files[fileCnt].listFiles((dir, name) -> name.toLowerCase().endsWith(".anm"));
					if (srcRefs.length != 0) {
						anms = new CharaAnm[srcRefs.length];
						for (int anmCnt = 0; anmCnt < anms.length; anmCnt++) {
							anms[anmCnt] = new CharaAnm(srcRefs[anmCnt], bigEndian);
							if (!anms[anmCnt].isValid()) srcRefs[anmCnt] = null;
							else if (srcRefs[anmCnt].getName().toLowerCase().contains("enemy"))
								srcRefs[anmCnt] = null;
						}
					}
					else {
						srcRefs = files[fileCnt].listFiles((dir, name) -> name.toLowerCase().endsWith(".cma"));
						if (srcRefs.length != 0) {
							cmas = new CharaCma[srcRefs.length];
							for (int cmaCnt = 0; cmaCnt < cmas.length; cmaCnt++) {
								cmas[cmaCnt] = new CharaCma(srcRefs[cmaCnt], bigEndian);
								if (!cmas[cmaCnt].isValid()) srcRefs[cmaCnt] = null;
							}
						}
						else {
							System.out.println("ERROR: " + files[fileCnt] + " does NOT point to a directory with ANM or CMA files!");
							System.exit(3);
						}
					}
				}
				else {
					if (args[fileCnt].matches("\\d+")) {
						cd = new CharaData();
						charaIds[fileCnt % 2] = Integer.parseUnsignedInt(args[fileCnt]);
						if (charaIds[fileCnt % 2] > 160) charaIds[fileCnt % 2] = 160;
						colVals[fileCnt % 2] = cd.getColX(charaIds[fileCnt % 2]);
						System.out.println(dirTypes[fileCnt % 2] + ": " + charaNames[charaIds[fileCnt % 2]]);
					}
					else {
						System.out.println("ERROR: " + args[fileCnt] + " is not a valid character ID!");
						System.exit(4);
					}
				}
			}
			String logDateTime = new SimpleDateFormat(DT_FORMAT).format(new Date());
			new File("./log/").mkdir();
			File log = new File("./log/animolto-" + logDateTime + ".log");
			FileWriter fw = new FileWriter(log);
			String out = "";
			if (paks[1] != null) {
				bigEndian = paks[1].isInBigEndian();
				cd = new CharaData();
			}
			float coefficient = colVals[0] / colVals[1];
			if (anms != null) {
				for (int anmCnt = 0; anmCnt < anms.length; anmCnt++) {
					if (srcRefs[anmCnt] == null) continue;
					String anmName = "[" + srcRefs[anmCnt].getName() + "]";
					System.out.println(anmName);
					anmName = anmName.replace("[", "[" + new SimpleDateFormat(DT_FORMAT).format(new Date()) + ": ");
					out += anmName + "\n";
					int[] boneIds = anms[anmCnt].getTranslationBoneIds();
					for (int boneId: boneIds) {
						if (boneId != 0) {
							CharaAnm newAnm = new CharaAnm(srcRefs[anmCnt], bigEndian);
							srcXyz = paks[0] != null ? paks[0].getPositions(boneId) : ValueHandler.getValArray(cd.getBoneDataFromId(boneId, charaIds[0]), bigEndian);
							dstXyz = paks[1] != null ? paks[1].getPositions(boneId) : ValueHandler.getValArray(cd.getBoneDataFromId(boneId, charaIds[1]), bigEndian);
							String anmResult = newAnm.writeNewCoordinates(coefficient, srcXyz, dstXyz, boneNames[boneId], boneId);
							System.out.println(anmResult);
							out += anmResult;
							numEditedFiles++;
						}
					}
				}
			}
			else if (cmas != null) {
				for (int cmaCnt = 0; cmaCnt < cmas.length; cmaCnt++) {
					if (srcRefs[cmaCnt] == null) continue;
					String cmaName = "[" + srcRefs[cmaCnt].getName() + "]";
					System.out.println(cmaName);
					cmaName = cmaName.replace("[", "[" + new SimpleDateFormat(DT_FORMAT).format(new Date()) + ": ");
					out += cmaName + "\n";
					String cmaResult = cmas[cmaCnt].writeNewOrdinates(coefficient);
					System.out.println(cmaResult);
					out += cmaResult;
					numEditedFiles++;
				}
			}
			fw.write(out);
			fw.close();
			long end = System.currentTimeMillis();
			String fileType = anms != null ? "ANM" : "CMA";
			System.out.printf("SUCCESS: %d %s files edited in %.3f seconds.\n", numEditedFiles, fileType, (end - start) / 1000.0);
		}
		else Program.launch(boneNames, charaNames);
	}	
}