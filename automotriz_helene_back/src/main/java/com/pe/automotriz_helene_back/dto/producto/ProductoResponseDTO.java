package com.pe.automotriz_helene_back.dto.producto;

import com.pe.automotriz_helene_back.model.Producto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class ProductoResponseDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private String imagen;
    private Integer cantidadTamanio;
    private Integer stock;
    private BigDecimal precioVenta;
    private Integer stockMinimo;
    private BigDecimal descuento;
    private Boolean enabled;
    private String categoria;
    private String marca;
    private String unidadMedida;
    private String tipoProducto;

    public ProductoResponseDTO(Producto producto) {
        this.id = producto.getId();
        this.nombre = producto.getNombre();
        this.descripcion = producto.getDescripcion();
        this.imagen = producto.getImagen();
        this.cantidadTamanio = producto.getCantidadTamanio();
        this.stock = producto.getStock();
        this.precioVenta = producto.getPrecioVenta();
        this.stockMinimo = producto.getStockMinimo();
        this.descuento = producto.getDescuento();
        this.enabled = producto.getEnabled();
        this.categoria = producto.getCategoria().getNombre();
        this.marca = producto.getMarca().getNombre();
        this.unidadMedida = producto.getUnidadMedida().getNombre();
        this.tipoProducto = producto.getTipoProducto().getNombre();
    }

}
