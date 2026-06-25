/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Maps to the `characterizations` table in icprc_new.
 *
 * Columns: characterization_id, experiment_id, compound_id,
 *          type (FTIR|UVVIS|MELTING_POINT), file_name, file_path,
 *          status (SUBMITTED|APPROVED|REJECTED), uploaded_at
 */
public class Characterization {

    private int    characterizationId;
    private int    experimentId;
    private int    compoundId;
    private String type;         // FTIR, UVVIS, MELTING_POINT
    private String fileName;
    private String filePath;
    private String status;       // SUBMITTED, APPROVED, REJECTED
    private String uploadedAt;
    // joined fields for display
    private String experimentTitle;
    private String compoundName;
    private String studentName;       // joined — for supervisor views

    public int getCharacterizationId() {
        return characterizationId;
    }

    public void setCharacterizationId(int characterizationId) {
        this.characterizationId = characterizationId;
    }

    public int getExperimentId() {
        return experimentId;
    }

    public void setExperimentId(int experimentId) {
        this.experimentId = experimentId;
    }

    public int getCompoundId() {
        return compoundId;
    }

    public void setCompoundId(int compoundId) {
        this.compoundId = compoundId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(String uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public String getExperimentTitle() {
        return experimentTitle;
    }

    public void setExperimentTitle(String experimentTitle) {
        this.experimentTitle = experimentTitle;
    }

    public String getCompoundName() {
        return compoundName;
    }

    public void setCompoundName(String compoundName) {
        this.compoundName = compoundName;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
}