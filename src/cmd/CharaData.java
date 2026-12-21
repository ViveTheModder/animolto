package cmd;
//ANIMOLTO: Character Data class by ViveTheJoestar
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class CharaData {
	private byte[] boneData, colData;
	private int[] boneIds = new int[68];
	
	public CharaData() throws IOException {
		for (int boneCnt = 0; boneCnt < boneIds.length; boneCnt++) boneIds[boneCnt] = boneCnt;
		RandomAccessFile boneDat = new RandomAccessFile(new File("./res/bone-data.dat"), "rw");
		RandomAccessFile colDat = new RandomAccessFile(new File("./res/col-data.dat"), "rw");
		boneData = new byte[(int) boneDat.length()];
		colData = new byte[(int) colDat.length()];
		boneDat.readFully(boneData);
		colDat.readFully(colData);
		boneDat.close();
		colDat.close();
	}
	
	public byte[] getBoneDataFromId(int boneId, int charaId) {
		byte[] data = new byte[16 * boneIds.length];
		System.arraycopy(boneData, data.length * charaId + 16 * boneId, data, 0, 12);
		return data;
	}
	public float getColX(int id) {
		byte[] data = new byte[4];
		System.arraycopy(colData, data.length * id, data, 0, data.length);
		return ValueHandler.getValFloat(data, false);
	}
}