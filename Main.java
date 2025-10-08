import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class Main {
    public static void main(String[] args) {
        System.out.println("__________Установка__________");

        String basePath = "C:/Users/Admin/Desktop/Games/";

        StringBuilder log = new StringBuilder();

        File srcM = new File(basePath,"Src/main");
        File srcT = new File(basePath,"Src/test");
        File resD = new File(basePath,"Res/drawables");
        File resV = new File(basePath,"Res/vectors");
        File resI = new File(basePath,"Res/icons");
        File savegames = new File(basePath,"Savegames");
        File temp = new File(basePath,"Temp");

        File[] dirs = {srcM, srcT, resD, resV, resI, savegames, temp};
        for (File dir : dirs){
            if (dir.mkdirs()) {
                log.append("Каталог ").append(dir.getPath()).append(" cоздан успешно\n");
            } else {
                log.append("Не удалось создать каталог ").append(dir.getPath()).append("\n");
            }
        }

        File[] files = {
                new File(srcM, "Main.java"),
                new File(srcM, "Utils.java"),
                new File(temp, "temp.txt")
        };

        for (File f : files){
            try {
                if (f.createNewFile()) {
                    log.append("Файл ").append(f).append(" создан успешно\n");
                } else {
                    log.append("Файл").append(f).append(" не удалось создать\n");
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        File tempFile = new File(temp, "temp.txt");
        try (FileWriter writer = new FileWriter(tempFile)){
            writer.write(log.toString());
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Установка завершена. Лог: \n" + log);


        System.out.println("__________Сохранение__________");

        GameProgress game1 = new GameProgress(200, 2, 88, 254.3);
        GameProgress game2 = new GameProgress(300, 8, 76, 260.5);
        GameProgress game3 = new GameProgress(100, 6, 4, 300.5);
        String savePath = basePath + "Savegames/";
        saveGame(savePath + "save1.dat", game1);
        saveGame(savePath + "save2.dat", game2);
        saveGame(savePath + "save3.dat", game3);

        zipFiles(savePath);

        System.out.println("__________Загрузка__________");

        openZip(savePath + "saves.zip", savePath);
        GameProgress progress = openProgress( savePath + "save3.dat");
        System.out.println(progress);

    }

    public static void saveGame(String basePath, GameProgress gameProgress){
        try (FileOutputStream fileOut = new FileOutputStream(basePath);
             ObjectOutputStream objOut = new ObjectOutputStream(fileOut)) {
            objOut.writeObject(gameProgress);
            System.out.println("Сохранено успешно" + basePath);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении: " + e.getMessage());
        }
    }

    public static void zipFiles(String basePath){
        String[] files = {"save1.dat", "save2.dat", "save3.dat"};

        try (ZipOutputStream zout = new ZipOutputStream(new FileOutputStream(basePath + "saves.zip"))) {
            for (String fileName : files) {
                File file = new File(basePath, fileName);
                if (!file.exists()){
                    System.out.println("Файл не найден" + fileName);
                    continue;
                }
                try (FileInputStream fis = new FileInputStream(file)) {
                    ZipEntry entry = new ZipEntry(file.getName());
                    zout.putNextEntry(entry);

                    byte[] buffer = new byte[fis.available()];
                    fis.read(buffer);
                    zout.write(buffer);
                    zout.closeEntry();

                    System.out.println("Добавлен в архив " + fileName);
                } catch (IOException e){
                    System.out.println(e.getMessage());
                }
                if (file.delete()){
                    System.out.println("Файл удален " + fileName);
                } else {
                    System.out.println("Не удалось удалить файл: " + fileName);
                }
            }

        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void openZip(String zipFilePath, String savePath){
        try (ZipInputStream zin = new ZipInputStream(new FileInputStream(zipFilePath))) {
            ZipEntry entry;
            String fileName;
            while ((entry = zin.getNextEntry()) != null){
                fileName = entry.getName();
                File newFile = new File(savePath, fileName);
                try (FileOutputStream fout = new FileOutputStream(newFile)) {
                    for (int c = zin.read(); c != -1; c = zin.read()) {
                        fout.write(c);
                    }
                    fout.flush();
                    zin.closeEntry();
                    System.out.println("Распокован файл: " + entry.getName());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static GameProgress openProgress(String zipFilePath){
        GameProgress gameProgress = null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(zipFilePath))) {
            gameProgress = (GameProgress) ois.readObject();
            System.out.println("Сохранение загружено" + zipFilePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
        return gameProgress;
    }
}
