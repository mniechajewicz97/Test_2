import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDate;
import java.util.*;
import java.io.*;
import java.io.IOException;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {

        //Pliki noworodki.txt oraz mamy.txt zawierają dane o dzieciach i ich matkach.
        //
        //Plik noworodki.txt – format wiersza (pola oddzielone spacją):
        //identyfikator  płeć(c/s)  imię  data_urodzenia  waga[g]  wzrost[cm]  identyfikator_matki
        //Przykład: 1 c Agnieszka 20-lis-1999 2450 48 33
        //
        //Plik mamy.txt – format wiersza:
        //identyfikator_matki  imię  wiek
        //Przykład: 1 Agata 25
        //
        //UWAGA: Zaimplementuj dwukierunkowe relacje (Matka ma listę dzieci, Dziecko ma obiekt Matka – nie samo id).
        //
        //Wykonaj następujące polecenia:
        //1. Podaj imię i wzrost najwyższego chłopca oraz imię i wzrost najwyższej dziewczynki (jest dokładnie jeden taki chłopiec i jedna taka dziewczynka).
        //2. W którym dniu urodziło się najwięcej dzieci? Podaj datę i liczbę dzieci (jest dokładnie jeden taki dzień).
        //3. Podaj imiona kobiet w wieku poniżej 25 lat, które urodziły dzieci o wadze powyżej 4000 g.
        //4. Podaj imiona i daty urodzenia dziewczynek, które odziedziczyły imię po matce.
        //5. W pliku noworodki.txt zapisane są informacje o narodzinach bliźniąt – bliźnięta mają tę samą datę urodzenia i ten sam identyfikator matki (Jacek+Agatka = Agatka+Jacek – ta sama para; brak trojaczków). Podaj daty, w których urodziły się bliźnięta.
        //
        //Czas: tydzień
        //Przypominam że im mniej poprawek tym lepiej.
        //Tutaj błędy kardynalne są podwójnie niebezpieczne, test ma być w 100% gotowy i przetestowany przed oddaniem.
        //
        //Powodzenia! 🤞
        Map<Integer, Mother> mothersMap = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader("src/mamy.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.trim().split("\\s+"); //bezpieczniejsza opcja, trim usuwa spacje z poczatku i konca a \\s usuwa jeden lub wiecej bialych znakow
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                int age = Integer.parseInt(parts[2]);
                Mother mother = new Mother(id, name, age);
                mothersMap.put(id, mother);

            }
            System.out.println(mothersMap.size()); //sprawdzamy czy petla dziala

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
                System.out.println(allNewborns.size()); //sprawdzamy czy petla dziala

                System.out.println("Zadanie 1: imie i wzrost najwyzszego chlopca oraz imie i wzrost najwyzszej dziewczynki \n");
                Newborn theHighestBoy = allNewborns.stream()
                        .filter(n -> n.getGender() == 's')
                        .max(Comparator.comparing(Newborn::getHeightCm)).orElse(null);
                System.out.println(theHighestBoy.getName() + ", height: " + theHighestBoy.getHeightCm());


                Newborn theHighestGirl = allNewborns.stream()
                        .filter(n -> n.getGender() == 'c')
                        .max(Comparator.comparing(Newborn::getHeightCm)).orElse(null);
                System.out.println(theHighestGirl.getName() + ", height: " + theHighestGirl.getHeightCm());

                System.out.println("Zadanie 2: Data, w której urodziło się najwięcej dzieci. Data i liczba dzieci\n");

                Map<LocalDate, Long> dateAndNumberOfNewborns = allNewborns.stream()
                        .collect(Collectors.groupingBy(n -> n.getDateOfBirth(), Collectors.counting()));

                Map.Entry<LocalDate, Long> maxEntry = dateAndNumberOfNewborns.entrySet().stream()
                        .max(Map.Entry.comparingByValue()).orElse(null);
                System.out.println(maxEntry.getKey() + ", " + maxEntry.getValue());

                System.out.println("Zadanie 3: Imiona kobiet w wieku poniżej 25 lat, które urodziły dzieci o wadze powyżej 4000 g.\n");

                List<String> namesOfMothers = allNewborns.stream()
                        .filter(n -> n.getWeightG() > 4000)
                        .map(n -> n.getMother())
                        .filter(m -> m.getAge() < 25)
                        .map(m -> m.getName())
                        .distinct().collect(Collectors.toList());
                System.out.println(namesOfMothers);

                System.out.println("Zadanie 4: Imiona i daty urodzenia dziewczynek, które odziedziczyły imię po matce\n");

                List<String> namesAndDateOfBirth = allNewborns.stream()
                        .filter(n -> n.getGender() == 'c')
                        .filter(n -> n.getName().equals(n.getMother().getName()))
                        .map(n -> n.getName() + " " + n.getDateOfBirth())
                        .collect(Collectors.toList());
                System.out.println(namesAndDateOfBirth);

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


        } catch (FileNotFoundException e) {
            System.out.println("File not found");
        } catch (IOException e) {
            System.out.println("I/O Error");
        }
    }
}
