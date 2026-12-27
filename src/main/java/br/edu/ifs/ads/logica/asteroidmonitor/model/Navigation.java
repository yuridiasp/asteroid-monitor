package br.edu.ifs.ads.logica.asteroidmonitor.model;

public class Navigation {
    private final int limite = 5;
    private final int totalRegistros;
    private final int lastPage;
    private int previousPage;
    private int nextPage;
    private int currentPage;

    public Navigation(int listSize) {
        this.totalRegistros = listSize;
        this.lastPage = (int) Math.ceil((double) totalRegistros / this.limite);
        this.goToInitPage();
    }

    public Navigation(int listSize, int currentPage) {
        this.totalRegistros = listSize;
        this.lastPage = (int) Math.ceil((double) totalRegistros / this.limite);
        this.goToCurrentPage(currentPage);
    }

    public void goToCurrentPage(Integer currentPage) {
        if(currentPage != null && currentPage <= this.lastPage) {
            this.currentPage = currentPage;
            this.previousPage = currentPage - 1;
            this.nextPage = currentPage + 1;
        } else {
            this.goToInitPage();
        }
    }

    public void goToInitPage() {
        this.currentPage = 1;
        this.previousPage = 0;
        this.nextPage = lastPage > this.currentPage ? this.currentPage + 1 : this.currentPage;
    }

    public void goToNextPage() {
        if(this.canNextPage()) {
            this.currentPage++;
            this.previousPage++;
            this.nextPage++;
        }
    }

    public void goToPreviousPage() {
        if(this.canPreviousPage()) {
            this.currentPage--;
            this.nextPage--;
            this.previousPage--;
        }
    }

    public boolean canNextPage() {
        return this.nextPage < this.lastPage + 1;
    }

    public boolean canPreviousPage() {
        return this.previousPage > 0;
    }

    public int getCurrentPage() {
        return this.currentPage;
    }
    public int getLastPage() {
        return this.lastPage;
    }
    public int getLimite() {
        return this.limite;
    }
    public int getNextPage() {
        return this.nextPage;
    }
    public int getPreviousPage() {
        return this.previousPage;
    }
    public int getTotalRegistros() {
        return this.totalRegistros;
    }

    @Override
    public String toString() {
        return "Navigation{" +
                "limite=" + limite +
                ", totalRegistros=" + totalRegistros +
                ", lastPage=" + lastPage +
                ", previousPage=" + previousPage +
                ", nextPage=" + nextPage +
                ", currentPage=" + currentPage +
                '}';
    }
}
