package com.example.tyranomanager;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ExcelLinkService {

    CharacterAppearanceRepository characterAppearanceRepository;
    AudioDataRepository audioDataRepository;
    SceneMemoRepository sceneMemoRepository;
    DirectionMemoRepository directionMemoRepository;

    private static final String DIRECTION_MEMO_SHEET_NAME = "演出メモ";

    public ExcelLinkService(CharacterAppearanceRepository characterAppearanceRepository,
            AudioDataRepository audioDataRepository,
            SceneMemoRepository sceneMemoRepository,
            DirectionMemoRepository directionMemoRepository) {

        this.characterAppearanceRepository = characterAppearanceRepository;
        this.audioDataRepository = audioDataRepository;
        this.sceneMemoRepository = sceneMemoRepository;
        this.directionMemoRepository = directionMemoRepository;
    }

    @Transactional
    public String importExcel(MultipartFile file) {

        try {

            Workbook workbook = WorkbookFactory.create(file.getInputStream());

            characterAppearanceRepository.deleteAll();
            audioDataRepository.deleteAll();
            sceneMemoRepository.deleteAll();
            directionMemoRepository.deleteAll();

            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {

                Sheet sheet = workbook.getSheetAt(i);
                String sceneName = sheet.getSheetName();

                if (DIRECTION_MEMO_SHEET_NAME.equals(sceneName)) {
                    importDirectionMemos(sheet);
                    continue;
                }

                String memo = null;

                Row row = sheet.getRow(1);

                if (row != null) {

                    Cell cell = row.getCell(0);

                    if (cell != null) {
                        memo = cell.getStringCellValue();
                    }
                }

                sceneMemoRepository.deleteBySceneName(sceneName);
                SceneMemo newMemo = new SceneMemo(sceneName, memo);
                sceneMemoRepository.save(newMemo);

                int charRowIdx = 6;

                characterAppearanceRepository.deleteBySceneName(sceneName);

                while (true) {

                    Row charRow = sheet.getRow(charRowIdx);

                    if (charRow == null) {
                        break;
                    }

                    Cell charNameCell = charRow.getCell(0);

                    if (charNameCell == null || charNameCell.getStringCellValue().isEmpty()) {
                        break;
                    }

                    Cell xCell = charRow.getCell(1);

                    int x = 0;

                    if (xCell != null) {

                        x = (int) xCell.getNumericCellValue();
                    }

                    Cell yCell = charRow.getCell(2);

                    int y = 0;

                    if (yCell != null) {

                        y = (int) yCell.getNumericCellValue();
                    }

                    Cell widthCell = charRow.getCell(3);

                    int width = 0;

                    if (widthCell != null) {

                        width = (int) widthCell.getNumericCellValue();
                    }

                    Cell heightCell = charRow.getCell(4);

                    int height = 0;

                    if (heightCell != null) {

                        height = (int) heightCell.getNumericCellValue();
                    }

                    Cell statusCell = charRow.getCell(5);

                    String status = null;

                    if (statusCell != null) {
                        status = statusCell.getStringCellValue();
                    }

                    Cell imageUrlCell = charRow.getCell(6);

                    String imageUrl = null;

                    if (imageUrlCell != null) {

                        imageUrl = imageUrlCell.getStringCellValue();
                    }

                    String name = charNameCell.getStringCellValue();

                    CharacterAppearance newApp = new CharacterAppearance(name, sceneName, status, x, y, width, height,
                            imageUrl);

                    characterAppearanceRepository.save(newApp);

                    charRowIdx++;
                }

                audioDataRepository.deleteBySceneName(sceneName);

                int audioRowIdx = 6;
                int appearanceNumber = 1;

                while (true) {
                    Row audioRow = sheet.getRow(audioRowIdx);

                    if (audioRow == null) {
                        break;
                    }

                    Cell typeCell = audioRow.getCell(8);

                    if (typeCell == null || typeCell.getStringCellValue().isEmpty()) {
                        break;
                    }

                    Cell audioNameCell = audioRow.getCell(9);

                    String audioName = null;

                    if (audioNameCell != null) {

                        audioName = audioNameCell.getStringCellValue();
                    }

                    Cell volumeCell = audioRow.getCell(10);

                    int volume = 0;

                    if (volumeCell != null) {

                        volume = (int) volumeCell.getNumericCellValue();
                    }

                    String type = typeCell.getStringCellValue();

                    AudioData newAudio = new AudioData(sceneName, audioName, volume, type, appearanceNumber);

                    audioDataRepository.save(newAudio);

                    audioRowIdx++;
                    appearanceNumber++;
                }
            }

            return "インポート成功！";

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Excelの形式または入力内容を確認してください。", e);
        }
    }

    private void importDirectionMemos(Sheet sheet) {

        int rowIdx = 1;

        while (true) {

            Row row = sheet.getRow(rowIdx);

            if (row == null) {
                break;
            }

            Cell titleCell = row.getCell(0);

            if (titleCell == null || titleCell.getStringCellValue().isEmpty()) {
                break;
            }

            String title = titleCell.getStringCellValue();

            Cell tagCell = row.getCell(1);

            String tag = tagCell != null ? tagCell.getStringCellValue() : null;

            Cell memoCell = row.getCell(2);

            String memo = memoCell != null ? memoCell.getStringCellValue() : null;

            Cell imageUrlCell = row.getCell(3);

            String imageUrl = imageUrlCell != null ? imageUrlCell.getStringCellValue() : null;

            DirectionMemo newMemo = new DirectionMemo(title, tag, memo, imageUrl);

            directionMemoRepository.save(newMemo);

            rowIdx++;
        }
    }

    public byte[] exportExcel() {
        try {

            Workbook workbook = new XSSFWorkbook();

            List<CharacterAppearance> appearances = characterAppearanceRepository.findAll();

            List<AudioData> audioDataList = audioDataRepository.findAll();

            Map<String, Integer> rowIndexBySheetName = new HashMap<>();

            for (CharacterAppearance app : appearances) {

                String sheetName = app.sceneName != null && !app.sceneName.isBlank()
                        ? app.sceneName
                        : "未設定";

                Sheet sheet = workbook.getSheet(sheetName);

                if (sheet == null) {
                    sheet = workbook.createSheet(sheetName);

                    Row memoTitleRow = sheet.createRow(0);
                    memoTitleRow.createCell(0).setCellValue("シーンメモ");

                    SceneMemo sceneMemo = sceneMemoRepository.findBySceneName(sheetName).orElse(null);

                    Row memoRow = sheet.createRow(1);
                    memoRow.createCell(0)
                            .setCellValue(sceneMemo != null && sceneMemo.memo != null ? sceneMemo.memo : "");

                    Row characterTitleRow = sheet.createRow(4);
                    characterTitleRow.createCell(0).setCellValue("キャラクター");

                    Row headerRow = sheet.createRow(5);
                    headerRow.createCell(0).setCellValue("名前");
                    headerRow.createCell(1).setCellValue("横位置");
                    headerRow.createCell(2).setCellValue("縦位置");
                    headerRow.createCell(3).setCellValue("横幅");
                    headerRow.createCell(4).setCellValue("高さ");
                    headerRow.createCell(5).setCellValue("状態");
                    headerRow.createCell(6).setCellValue("画像URL");

                    characterTitleRow.createCell(8).setCellValue("音");

                    headerRow.createCell(8).setCellValue("種別");
                    headerRow.createCell(9).setCellValue("名前");
                    headerRow.createCell(10).setCellValue("音量");

                    rowIndexBySheetName.put(sheetName, 6);
                }

                int rowIndex = rowIndexBySheetName.get(sheetName);

                Row dataRow = sheet.createRow(rowIndex);
                dataRow.createCell(0).setCellValue(app.characterName != null ? app.characterName : "");
                dataRow.createCell(1).setCellValue(app.posX);
                dataRow.createCell(2).setCellValue(app.posY);
                dataRow.createCell(3).setCellValue(app.width);
                dataRow.createCell(4).setCellValue(app.height);
                dataRow.createCell(5).setCellValue(app.status != null ? app.status : "");
                dataRow.createCell(6).setCellValue(app.imageUrl != null ? app.imageUrl : "");

                rowIndexBySheetName.put(sheetName, rowIndex + 1);
            }

            Map<String, Integer> audioRowIndexBySheetName = new HashMap<>();

            for (AudioData audio : audioDataList) {
                String sheetName = audio.sceneName != null && !audio.sceneName.isBlank()
                        ? audio.sceneName
                        : "未設定";

                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {

                    continue;
                }

                int audioRowIndex = audioRowIndexBySheetName.getOrDefault(sheetName, 6);

                Row audioRow = sheet.getRow(audioRowIndex);
                if (audioRow == null) {
                    audioRow = sheet.createRow(audioRowIndex);
                }

                audioRow.createCell(8).setCellValue(audio.type != null ? audio.type : "");
                audioRow.createCell(9).setCellValue(audio.audioName != null ? audio.audioName : "");
                audioRow.createCell(10).setCellValue(audio.volume);

                audioRowIndexBySheetName.put(sheetName, audioRowIndex + 1);
            }

            Sheet directionMemoSheet = workbook.createSheet(DIRECTION_MEMO_SHEET_NAME);

            Row directionHeaderRow = directionMemoSheet.createRow(0);
            directionHeaderRow.createCell(0).setCellValue("タイトル");
            directionHeaderRow.createCell(1).setCellValue("タグ");
            directionHeaderRow.createCell(2).setCellValue("メモ");
            directionHeaderRow.createCell(3).setCellValue("画像URL");

            List<DirectionMemo> directionMemos = directionMemoRepository.findAll();

            for (int i = 0; i < directionMemos.size(); i++) {

                DirectionMemo directionMemo = directionMemos.get(i);

                Row directionRow = directionMemoSheet.createRow(i + 1);
                directionRow.createCell(0).setCellValue(directionMemo.title != null ? directionMemo.title : "");
                directionRow.createCell(1).setCellValue(directionMemo.tag != null ? directionMemo.tag : "");
                directionRow.createCell(2).setCellValue(directionMemo.memo != null ? directionMemo.memo : "");
                directionRow.createCell(3)
                        .setCellValue(directionMemo.imageUrl != null ? directionMemo.imageUrl : "");
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            workbook.write(outputStream);

            workbook.close();

            return outputStream.toByteArray();
        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }
}
