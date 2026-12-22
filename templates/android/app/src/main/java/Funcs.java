public class Funcs {
    private static int buffer_size = 1024 * 8;

    public static String readAsset(String path) {
        try {
            InputStream inputStream = getAssets().open(path);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            byte[] buffer = new byte[buffer_size];
            while (true) {
                int readed = inputStream.read(buffer);
                if (readed <= 0) break;
                outputStream.write(buffer, 0, readed);
            }

            inputStream.close();

            return outputStream.toString("UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static byte[] readAssetBytes(String path) {
        try {
            InputStream inputStream = getAssets().open(path);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            byte[] buffer = new byte[buffer_size];
            while (true) {
                int readed = inputStream.read(buffer);
                if (readed <= 0) break;
                outputStream.write(buffer, 0, readed);
            }

            inputStream.close();

            return outputStream.toBytesArray();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}