package com.pe.automotriz_helene_back.service;

import com.pe.automotriz_helene_back.dto.producto.ActualizarProductoDTO;
import com.pe.automotriz_helene_back.dto.producto.CrearProductoDTO;
import com.pe.automotriz_helene_back.dto.producto.ProductoResponseDTO;
import com.pe.automotriz_helene_back.model.*;
import com.pe.automotriz_helene_back.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final MarcaRepository marcaRepository;
    private final UnidadMedidaRepository unidadMedidaRepository;
    private final TipoProductoRepository tipoProductoRepository;

    @Value("${upload.path}")
    private String UPLOAD_DIR;

    private static final String PRODUCTOS_SUBDIR = "productos";

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> listarTodos() {
        return productoRepository.findAll().stream()
                .map(ProductoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> listarActivos() {
        return productoRepository.findByEnabled(true).stream()
                .map(ProductoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProductoResponseDTO buscarPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));
        return new ProductoResponseDTO(producto);
    }

    @Transactional
    public ProductoResponseDTO crear(CrearProductoDTO dto, MultipartFile imagen) {
        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("La imagen es obligatoria");
        }

        validarUnicidadProducto(dto.getNombre(), dto.getMarcaId(), dto.getTipoProductoId(),
                dto.getUnidadMedidaId(), dto.getCantidadTamanio(), null);

        Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
        if (!categoria.getEnabled()) {
            throw new IllegalArgumentException("La categoría no está activa");
        }

        Marca marca = marcaRepository.findById(dto.getMarcaId())
                .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada"));
        if (!marca.getEnabled()) {
            throw new IllegalArgumentException("La marca no está activa");
        }

        UnidadMedida unidadMedida = unidadMedidaRepository.findById(dto.getUnidadMedidaId())
                .orElseThrow(() -> new IllegalArgumentException("Unidad de medida no encontrada"));
        if (!unidadMedida.getEnabled()) {
            throw new IllegalArgumentException("La unidad de medida no está activa");
        }

        TipoProducto tipoProducto = tipoProductoRepository.findById(dto.getTipoProductoId())
                .orElseThrow(() -> new IllegalArgumentException("Tipo de producto no encontrado"));
        if (!tipoProducto.getEnabled()) {
            throw new IllegalArgumentException("El tipo de producto no está activo");
        }

        String rutaImagen = guardarImagen(imagen);

        Producto producto = new Producto(
                dto.getNombre(),
                dto.getDescripcion(),
                rutaImagen,
                dto.getCantidadTamanio(),
                dto.getPrecioVenta(),
                dto.getStockMinimo(),
                categoria,
                marca,
                unidadMedida,
                tipoProducto
        );

        if (dto.getStock() != null) {
            producto.setStock(dto.getStock());
        }

        if (dto.getDescuento() != null) {
            producto.setDescuento(dto.getDescuento());
        }

        Producto productoGuardado = productoRepository.save(producto);
        return new ProductoResponseDTO(productoGuardado);
    }

    @Transactional
    public ProductoResponseDTO actualizar(Long id, ActualizarProductoDTO dto, MultipartFile imagen) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        String nombreActualizar = dto.getNombre() != null && !dto.getNombre().trim().isEmpty()
                ? dto.getNombre().trim()
                : producto.getNombre();
        Long marcaIdActualizar = dto.getMarcaId() != null ? dto.getMarcaId() : producto.getMarca().getId();
        Long tipoProductoIdActualizar = dto.getTipoProductoId() != null ? dto.getTipoProductoId() : producto.getTipoProducto().getId();
        Long unidadMedidaIdActualizar = dto.getUnidadMedidaId() != null ? dto.getUnidadMedidaId() : producto.getUnidadMedida().getId();
        Integer cantidadTamanioActualizar = dto.getCantidadTamanio() != null ? dto.getCantidadTamanio() : producto.getCantidadTamanio();

        validarUnicidadProducto(nombreActualizar, marcaIdActualizar, tipoProductoIdActualizar,
                unidadMedidaIdActualizar, cantidadTamanioActualizar, id);

        if (dto.getNombre() != null && !dto.getNombre().trim().isEmpty()) {
            producto.setNombre(dto.getNombre().trim());
        }

        if (dto.getDescripcion() != null) {
            producto.setDescripcion(dto.getDescripcion());
        }

        if (dto.getCantidadTamanio() != null) {
            producto.setCantidadTamanio(dto.getCantidadTamanio());
        }

        if (dto.getPrecioVenta() != null) {
            producto.setPrecioVenta(dto.getPrecioVenta());
        }

        if (dto.getStockMinimo() != null) {
            producto.setStockMinimo(dto.getStockMinimo());
        }

        if (dto.getStock() != null) {
            producto.setStock(dto.getStock());
        }

        if (dto.getDescuento() != null) {
            producto.setDescuento(dto.getDescuento());
        }

        if (dto.getEnabled() != null){
            producto.setEnabled(dto.getEnabled());
        }

        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaRepository.findById(dto.getCategoriaId())
                    .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada"));
            if (!categoria.getEnabled()) {
                throw new IllegalArgumentException("La categoría no está activa");
            }
            producto.setCategoria(categoria);
        }

        if (dto.getMarcaId() != null) {
            Marca marca = marcaRepository.findById(dto.getMarcaId())
                    .orElseThrow(() -> new IllegalArgumentException("Marca no encontrada"));
            if (!marca.getEnabled()) {
                throw new IllegalArgumentException("La marca no está activa");
            }
            producto.setMarca(marca);
        }

        if (dto.getUnidadMedidaId() != null) {
            UnidadMedida unidadMedida = unidadMedidaRepository.findById(dto.getUnidadMedidaId())
                    .orElseThrow(() -> new IllegalArgumentException("Unidad de medida no encontrada"));
            if (!unidadMedida.getEnabled()) {
                throw new IllegalArgumentException("La unidad de medida no está activa");
            }
            producto.setUnidadMedida(unidadMedida);
        }

        if (dto.getTipoProductoId() != null) {
            TipoProducto tipoProducto = tipoProductoRepository.findById(dto.getTipoProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Tipo de producto no encontrado"));
            if (!tipoProducto.getEnabled()) {
                throw new IllegalArgumentException("El tipo de producto no está activo");
            }
            producto.setTipoProducto(tipoProducto);
        }

        if (imagen != null && !imagen.isEmpty()) {
            String rutaImagenNueva = guardarImagen(imagen);
            String imagenAntigua = producto.getImagen();
            producto.setImagen(rutaImagenNueva);

            if (imagenAntigua != null) {
                eliminarArchivo(imagenAntigua);
            }
        }

        Producto productoActualizado = productoRepository.save(producto);
        return new ProductoResponseDTO(productoActualizado);
    }

    @Transactional
    public ProductoResponseDTO cambiarEstado(Long id, Boolean enabled) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado"));

        producto.setEnabled(enabled);
        Producto productoActualizado = productoRepository.save(producto);

        return new ProductoResponseDTO(productoActualizado);
    }

    /*METODOS AUXILIARES*/
    private void validarUnicidadProducto(String nombre, Long marcaId, Long tipoProductoId,
                                         Long unidadMedidaId, Integer cantidadTamanio, Long idExcluir) {
        Optional<Producto> productoExistente = productoRepository
                .findByNombreAndMarcaIdAndTipoProductoIdAndUnidadMedidaIdAndCantidadTamanio(
                        nombre, marcaId, tipoProductoId, unidadMedidaId, cantidadTamanio);

        if (productoExistente.isPresent() && (idExcluir == null || !productoExistente.get().getId().equals(idExcluir))) {
            throw new IllegalArgumentException("Ya existe un producto igual");
        }
    }

    private String guardarImagen(MultipartFile file) {
        Path uploadPath = Paths.get(UPLOAD_DIR, PRODUCTOS_SUBDIR);
        File uploadDir = uploadPath.toFile();

        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
            throw new RuntimeException("No se pudo crear el directorio de uploads para productos");
        }

        String extension = getExtension(file.getOriginalFilename());
        String nombreArchivo = UUID.randomUUID().toString() + extension;
        Path rutaCompleta = uploadPath.resolve(nombreArchivo);

        try {
            Files.write(rutaCompleta, file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar la imagen: " + e.getMessage());
        }

        return PRODUCTOS_SUBDIR + "/" + nombreArchivo;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return ".jpg";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private void eliminarArchivo(String nombreArchivo) {
        try {
            Path ruta = Paths.get(UPLOAD_DIR, nombreArchivo);
            Files.deleteIfExists(ruta);
        } catch (Exception e) {
            log.warn("No se pudo eliminar el archivo: {}", nombreArchivo);
        }
    }

}
