import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;
import java.util.*;
import java.io.*;
import java.io.IOException;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {

        Map<Integer, Mother> mothersMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader("src/mamy.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                int age = Integer.parseInt(parts[2]);
                Mother mother = new Mother(id, name, age);
                mothersMap.put(id, mother);

            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found");
        } catch (IOException e) {
            System.out.println("I/O Error");
        }

        List<Newborn> allNewborns = new ArrayList<>();
        try (BufferedReader brNewborns = new BufferedReader(new FileReader("src/noworodki.txt"))) {

            String line2;
            while ((line2 = brNewborns.readLine()) != null) {
                String[] parts = line2.trim().split("\\s+");
                int id = Integer.parseInt(parts[0]);
                char gender = parts[1].charAt(0);
                String name = parts[2];
                LocalDate dateOfBirth = LocalDate.parse(parts[3]);
                int weightG = Integer.parseInt(parts[4]);
                int heightCm = Integer.parseInt(parts[5]);
                int motherId = Integer.parseInt(parts[6]);
                Mother mother = mothersMap.get(motherId);
                if (mother == null) {
                    throw new RuntimeException("Mother with id " + motherId + " does not exist");
                }
                Newborn newborn = new Newborn(id, gender, name, dateOfBirth, weightG, heightCm, mother);
                allNewborns.add(newborn);

            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found");
        } catch (IOException e) {
            System.out.println("I/O Error");
        }

        System.out.println();
        System.out.println("Zadanie 1: imie i wzrost najwyzszego chlopca oraz imie i wzrost najwyzszej dziewczynki \n");
        allNewborns.stream()
                .filter(n -> n.getGender() == 's')
                .max(Comparator.comparing(Newborn::getHeightCm))
                .ifPresent(b -> System.out.println(b.getName() + ", height: " + b.getHeightCm()));


        allNewborns.stream()
                .filter(n -> n.getGender() == 'c')
                .max(Comparator.comparing(Newborn::getHeightCm))
                .ifPresent(g -> System.out.println(g.getName() + ", height: " + g.getHeightCm()));

        System.out.println();
        System.out.println("Zadanie 2: Data, w której urodziło się najwięcej dzieci. Data i liczba dzieci\n");

        Map<LocalDate, Long> dateAndNumberOfNewborns = allNewborns.stream()
                .collect(Collectors.groupingBy(n -> n.getDateOfBirth(), Collectors.counting()));

        dateAndNumberOfNewborns.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(e -> System.out.println(e.getKey() + ", " + e.getValue()));

        System.out.println();
        System.out.println("Zadanie 3: Imiona kobiet w wieku poniżej 25 lat, które urodziły dzieci o wadze powyżej 4000 g.\n");

        List<String> namesOfMothers = allNewborns.stream()
                .filter(n -> n.getWeightG() > 4000)
                .map(n -> n.getMother())
                .filter(m -> m.getAge() < 25)
                .map(m -> m.getName())
                .distinct().collect(Collectors.toList());
        System.out.println(namesOfMothers);

        List<String> namesOfMothers2 = mothersMap.entrySet().stream()
                .map(m -> m.getValue())
                .filter(m -> m.getAge() < 25)
                .filter(m -> m.getNewborns().stream()
                        .anyMatch(n -> n.getWeightG() > 4000))
                .map(mother -> mother.getName()).toList();
        System.out.println(namesOfMothers2);

        System.out.println();
        System.out.println("Zadanie 4: Imiona i daty urodzenia dziewczynek, które odziedziczyły imię po matce\n");

        List<String> namesAndDateOfBirth = allNewborns.stream()
                .filter(n -> n.getGender() == 'c')
                .filter(n -> n.getName().equals(n.getMother().getName()))
                .map(n -> n.getName() + " " + n.getDateOfBirth())
                .collect(Collectors.toList());
        System.out.println(namesAndDateOfBirth);

        System.out.println();
        System.out.println("Zadanie 5: W pliku noworodki.txt zapisane są informacje o narodzinach bliźniąt – " +
                "bliźnięta mają tę samą datę urodzenia i ten sam identyfikator matki " +
                "(Jacek+Agatka = Agatka+Jacek – ta sama para; brak trojaczków). Podaj daty, w których urodziły się bliźnięta\n");

        Map<String, List<Newborn>> twins = allNewborns.stream()
                .collect(Collectors.groupingBy(n -> n.getDateOfBirth() + ", " + n.getMother().getId()));
        twins.entrySet().stream()
                .filter(n -> n.getValue().size() == 2)
                .map(n -> n.getValue().get(0).getDateOfBirth())
                .distinct()
                .forEach(System.out::println);

    }


}

