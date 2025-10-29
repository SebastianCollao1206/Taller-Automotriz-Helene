package com.pe.automotriz_helene_back.dto.producto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ActualizarProductoDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 200, message = "El nombre debe tener entre 2 y 200 caracteres")
    private String nombre;

    @NotNull(message = "La descripción es necesaria")
    private String descripcion;

    @NotNull(message = "La cantidad/tamaño es obligatoria")
    @Min(value = 1, message = "La cantidad/tamaño debe ser mayor a 0")
    private Integer cantidadTamanio;

    @NotNull(message = "El precio de venta es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private BigDecimal precioVenta;

    @NotNull(message = "Es necesario definir un stock mínimo para el producto")
    @Min (value = 1, message = "El stock mínimo debe de ser al menos 1")
    private Integer stockMinimo;

    private Integer stock;

    private BigDecimal descuento;

    private Boolean enabled;

    @NotNull(message = "La categoría es obligatoria")
    private Long categoriaId;

    @NotNull(message = "La marca es obligatoria")
    private Long marcaId;

    @NotNull(message = "La unidad de medida es obligatoria")
    private Long unidadMedidaId;

    @NotNull(message = "El tipo de producto es obligatorio")
    private Long tipoProductoId;

}
