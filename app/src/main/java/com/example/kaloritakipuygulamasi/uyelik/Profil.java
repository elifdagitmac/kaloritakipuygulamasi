package com.example.kaloritakipuygulamasi.uyelik;

// Kullanıcının beden ve sağlık bilgileri (hedef kalori buradan hesaplanır)
public class Profil {
    public int yas;
    public int cinsiyet;        // 0 kadın, 1 erkek, 2 belirtmek istemiyor
    public int boy;             // cm
    public double kilo;         // kg
    public int aktivite;        // 0 az, 1 hafif, 2 orta, 3 çok
    public int amac = 1;        // 0 kilo ver, 1 kilo koru, 2 kilo al, 3 yağ yak
    public String rahatsizliklar = "";   // seçilen rahatsızlık numaraları: "0,3"
    public String ilac = "";
}
