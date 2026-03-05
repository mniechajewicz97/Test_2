import java.time.LocalDate;

public class Newborn {
    private int id;
    private char gender;
    private String name;
    private LocalDate dateOfBirth;
    private int weightG;
    private int heightCm;
    private Mother mother;

    public Newborn(int id, char gender, String name, LocalDate dateOfBirth, int weightG, int heightCm, Mother mother) {
    this.id = id;
    this.gender = gender;
    this.name = name;
    this.dateOfBirth = dateOfBirth;
    this.weightG = weightG;
    this.heightCm = heightCm;
    this.mother = mother;
    mother.addNewborn(this);

    }

    public char getGender() {
        return gender;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public int getWeightG() {
        return weightG;
    }

    public int getHeightCm() {
        return heightCm;
    }

    public Mother getMother() {
        return mother;
    }
}
