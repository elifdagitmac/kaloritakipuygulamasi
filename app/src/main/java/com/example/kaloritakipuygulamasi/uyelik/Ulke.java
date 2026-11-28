package com.example.kaloritakipuygulamasi.uyelik;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Telefon numarası için ülke kodu listesi. Her ülkenin numara uzunluğu (rakam sayısı) ayrı kontrol edilir.
// Not: Kurallar yaygın cep telefonu biçimlerine göre YAKLAŞIKTIR.
public class Ulke {
    private final String iso;       // "TR"
    private final String kod;       // "+90"
    private final int enaz;        // en az rakam sayısı (ülke kodu hariç)
    private final int enCok;
    private final String baslangic; // numaranın başlaması gereken rakam(lar), boşsa serbest

    private Ulke(String iso, String kod, int enaz, int enCok, String baslangic) {
        this.iso = iso;
        this.kod = kod;
        this.enaz = enaz;
        this.enCok = enCok;
        this.baslangic = baslangic;
    }

    public String getIso() { return iso; }
    public String getKod() { return kod; }
    public int getEnAz() { return enaz; }
    public int getEnCok() { return enCok; }
    public String getBaslangic() { return baslangic; }

    @Override
    public String toString() {
        return bayrak() + "  " + new Locale("", iso).getDisplayCountry() + "  (" + kod + ")";
    }

    // "TR" -> bayrak emojisi
    public String bayrak() {
        int a = Character.codePointAt(iso, 0) - 'A' + 0x1F1E6;
        int b = Character.codePointAt(iso, 1) - 'A' + 0x1F1E6;
        return new String(Character.toChars(a)) + new String(Character.toChars(b));
    }

    public static List<Ulke> liste() {
        List<Ulke> l = new ArrayList<>();
        l.add(new Ulke("TR", "+90", 10, 10, "5"));
        l.add(new Ulke("DE", "+49", 10, 11, "1"));
        l.add(new Ulke("GB", "+44", 10, 10, "7"));
        l.add(new Ulke("US", "+1", 10, 10, ""));
        l.add(new Ulke("CA", "+1", 10, 10, ""));
        l.add(new Ulke("FR", "+33", 9, 9, "67"));
        l.add(new Ulke("ES", "+34", 9, 9, "67"));
        l.add(new Ulke("IT", "+39", 9, 10, "3"));
        l.add(new Ulke("NL", "+31", 9, 9, "6"));
        l.add(new Ulke("BE", "+32", 9, 9, "4"));
        l.add(new Ulke("AT", "+43", 10, 13, "6"));
        l.add(new Ulke("CH", "+41", 9, 9, "7"));
        l.add(new Ulke("SE", "+46", 9, 9, "7"));
        l.add(new Ulke("NO", "+47", 8, 8, "49"));
        l.add(new Ulke("DK", "+45", 8, 8, ""));
        l.add(new Ulke("FI", "+358", 9, 10, "4"));
        l.add(new Ulke("PL", "+48", 9, 9, ""));
        l.add(new Ulke("PT", "+351", 9, 9, "9"));
        l.add(new Ulke("GR", "+30", 10, 10, "6"));
        l.add(new Ulke("CY", "+357", 8, 8, "9"));
        l.add(new Ulke("BG", "+359", 8, 9, ""));
        l.add(new Ulke("RO", "+40", 9, 9, "7"));
        l.add(new Ulke("RU", "+7", 10, 10, "9"));
        l.add(new Ulke("UA", "+380", 9, 9, ""));
        l.add(new Ulke("AZ", "+994", 9, 9, ""));
        l.add(new Ulke("GE", "+995", 9, 9, "5"));
        l.add(new Ulke("KZ", "+7", 10, 10, "7"));
        l.add(new Ulke("UZ", "+998", 9, 9, "9"));
        l.add(new Ulke("SA", "+966", 9, 9, "5"));
        l.add(new Ulke("AE", "+971", 9, 9, "5"));
        l.add(new Ulke("QA", "+974", 8, 8, ""));
        l.add(new Ulke("KW", "+965", 8, 8, ""));
        l.add(new Ulke("JO", "+962", 9, 9, "7"));
        l.add(new Ulke("LB", "+961", 7, 8, ""));
        l.add(new Ulke("IQ", "+964", 10, 10, "7"));
        l.add(new Ulke("IR", "+98", 10, 10, "9"));
        l.add(new Ulke("EG", "+20", 10, 10, "1"));
        l.add(new Ulke("MA", "+212", 9, 9, ""));
        l.add(new Ulke("DZ", "+213", 9, 9, ""));
        l.add(new Ulke("TN", "+216", 8, 8, ""));
        l.add(new Ulke("IN", "+91", 10, 10, ""));
        l.add(new Ulke("PK", "+92", 10, 10, "3"));
        l.add(new Ulke("CN", "+86", 11, 11, "1"));
        l.add(new Ulke("JP", "+81", 10, 10, ""));
        l.add(new Ulke("KR", "+82", 9, 10, "1"));
        l.add(new Ulke("AU", "+61", 9, 9, "4"));
        l.add(new Ulke("NZ", "+64", 8, 10, "2"));
        l.add(new Ulke("BR", "+55", 10, 11, ""));
        l.add(new Ulke("MX", "+52", 10, 10, ""));
        l.add(new Ulke("AR", "+54", 10, 10, ""));
        return l;
    }
}
