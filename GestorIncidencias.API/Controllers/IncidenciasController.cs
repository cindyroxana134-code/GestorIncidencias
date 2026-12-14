using GestorIncidencias.Aplicacion.Servicios;
using GestorIncidencias.Dominio;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace GestorIncidencias.API.Controllers;

[ApiController]
[Route("api/[controller]")]
[Authorize]
public class IncidenciasController : ControllerBase
{
    private readonly IncidenciaService _service;

    public IncidenciasController(IncidenciaService service)
    {
        _service = service;
    }

    [HttpGet]
    public async Task<IActionResult> ObtenerTodas()
    {
        var incidencias = await _service.ObtenerTodasAsync();
        return Ok(incidencias);
    }

    [HttpGet("{id}")]
    public async Task<IActionResult> ObtenerPorId(int id)
    {
        var incidencia = await _service.ObtenerPorIdAsync(id);

        if (incidencia is null)
            return NotFound(new { mensaje = "Incidencia no encontrada." });

        return Ok(incidencia);
    }

    [HttpPost]
    public async Task<IActionResult> Crear([FromBody] Incidencia incidencia)
    {
        if (incidencia is null ||
            string.IsNullOrWhiteSpace(incidencia.Titulo) ||
            string.IsNullOrWhiteSpace(incidencia.Descripcion))
        {
            return BadRequest(new
            {
                mensaje = "El título y la descripción son obligatorios."
            });
        }

        if (!EstadoValido(incidencia.Estado))
        {
            return BadRequest(new
            {
                mensaje = "El estado debe ser Abierta o Resuelta."
            });
        }

        try
        {
            incidencia.Id = 0;
            incidencia.Titulo = incidencia.Titulo.Trim();
            incidencia.Descripcion = incidencia.Descripcion.Trim();
            incidencia.Estado = incidencia.Estado.Trim();
            incidencia.FechaCreacion = DateTime.UtcNow;

            var creada = await _service.CrearAsync(incidencia);

            return CreatedAtAction(
                nameof(ObtenerPorId),
                new { id = creada.Id },
                creada
            );
        }
        catch (ArgumentException ex)
        {
            return BadRequest(new { mensaje = ex.Message });
        }
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Actualizar(
        int id,
        [FromBody] Incidencia incidencia)
    {
        if (incidencia is null ||
            string.IsNullOrWhiteSpace(incidencia.Titulo) ||
            string.IsNullOrWhiteSpace(incidencia.Descripcion))
        {
            return BadRequest(new
            {
                mensaje = "El título y la descripción son obligatorios."
            });
        }

        if (!EstadoValido(incidencia.Estado))
        {
            return BadRequest(new
            {
                mensaje = "El estado debe ser Abierta o Resuelta."
            });
        }

        var existente = await _service.ObtenerPorIdAsync(id);

        if (existente is null)
        {
            return NotFound(new
            {
                mensaje = "Incidencia no encontrada."
            });
        }

        try
        {
            existente.Titulo = incidencia.Titulo.Trim();
            existente.Descripcion = incidencia.Descripcion.Trim();
            existente.Estado = incidencia.Estado.Trim();

            await _service.ActualizarAsync(existente);

            return Ok(existente);
        }
        catch (ArgumentException ex)
        {
            return BadRequest(new { mensaje = ex.Message });
        }
    }

    [HttpPatch("{id}/estado")]
    public async Task<IActionResult> CambiarEstado(
        int id,
        [FromBody] CambiarEstadoRequest request)
    {
        if (request is null || !EstadoValido(request.Estado))
        {
            return BadRequest(new
            {
                mensaje = "El estado debe ser Abierta o Resuelta."
            });
        }

        var incidencia = await _service.ObtenerPorIdAsync(id);

        if (incidencia is null)
        {
            return NotFound(new
            {
                mensaje = "Incidencia no encontrada."
            });
        }

        incidencia.Estado = request.Estado.Trim();

        await _service.ActualizarAsync(incidencia);

        return Ok(incidencia);
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Eliminar(int id)
    {
        var incidencia = await _service.ObtenerPorIdAsync(id);

        if (incidencia is null)
        {
            return NotFound(new
            {
                mensaje = "Incidencia no encontrada."
            });
        }

        await _service.EliminarAsync(id);

        return NoContent();
    }

    private static bool EstadoValido(string? estado)
    {
        return estado?.Trim().Equals(
            "Abierta",
            StringComparison.OrdinalIgnoreCase) == true
            ||
            estado?.Trim().Equals(
                "Resuelta",
                StringComparison.OrdinalIgnoreCase) == true;
    }
}

public class CambiarEstadoRequest
{
    public string Estado { get; set; } = string.Empty;
}
