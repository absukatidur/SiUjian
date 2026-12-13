package model;

import java.util.Collections;
import java.util.List;
import exception.ValidasiException;

public class PilihanGanda extends Question {

    public static final int MIN_OPSI = 2;
    public static final int MAKS_OPSI = 5;

    private boolean acakOpsi;

    @Override
    public TipeSoal getTipe() {
        return TipeSoal.PILIHAN_GANDA;
    }

    @Override
    public void validasiOpsi() throws ValidasiException {
        int jumlah = getOptions().size();
        if (jumlah < MIN_OPSI || jumlah > MAKS_OPSI) {
            throw new ValidasiException("Soal pilihan ganda harus memiliki "
                    + MIN_OPSI + " sampai " + MAKS_OPSI + " pilihan jawaban.");
        }
        validasiDasar();
    }

    // Jika acakOpsi aktif, urutan pilihan diacak untuk tiap mahasiswa. //
    @Override
    public List<QuestionOption> getOpsiUntukDitampilkan() {
        List<QuestionOption> opsi = super.getOpsiUntukDitampilkan();
        if (acakOpsi) {
            Collections.shuffle(opsi);
        }
        return opsi;
    }

    public boolean isAcakOpsi() {
        return acakOpsi;
    }

    public void setAcakOpsi(boolean acakOpsi) {
        this.acakOpsi = acakOpsi;
    }
}
