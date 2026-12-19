package repository;

import dto.ShopReportDTO;
import model.Shop;

import java.time.LocalDate;
import java.util.List;

public interface ReportRepository {
    public List<Shop> getShopByFilters(
            LocalDate dataInicio,
            LocalDate dataFim,
            Float valorMinimo);

    public ShopReportDTO getReportByDate(
            LocalDate dataInicio,
            LocalDate dataFim);
}