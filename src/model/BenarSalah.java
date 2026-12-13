package model;

import exception.ValidasiException;

public class BenarSalah extends Question {

    public static final String TEKS_BENAR = "Benar";
    public static final String TEKS_SALAH = "Salah";

    @Override
    public TipeSoal getTipe() {
        return TipeSoal.BENAR_SALAH;
    }

    @Override
    public void validasiOpsi() throws ValidasiException {
        if (getOptions().size() != 2) {
            throw new ValidasiException("Soal benar/salah harus memiliki tepat 2 pilihan.");
        }
        validasiDasar();
    }

    // Mengisi opsi "Benar" dan "Salah" sekaligus menentukan kuncinya. //
    public void setKunci(boolean pernyataanBenar) {
        clearOptions();
        addOption(new QuestionOption(TEKS_BENAR, pernyataanBenar));
        addOption(new QuestionOption(TEKS_SALAH, !pernyataanBenar));
    }
}
