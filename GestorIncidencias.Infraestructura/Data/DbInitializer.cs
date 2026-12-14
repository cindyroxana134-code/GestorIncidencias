using GestorIncidencias.Aplicacion.Interfaces;
using GestorIncidencias.Dominio;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;

namespace GestorIncidencias.Infraestructura.Data;

public static class DbInitializer
{
    public static async Task InicializarAsync(
        AppDbContext context,
        IPasswordHashService passwordService,
        IConfiguration configuration)
    {
        var correo = configuration["DemoUser:Correo"];
        var password = configuration["DemoUser:Password"];

        if (string.IsNullOrWhiteSpace(correo) ||
            string.IsNullOrWhiteSpace(password))
        {
            throw new InvalidOperationException(
                "Faltan las credenciales del usuario de prueba.");
        }

        var usuario = await context.Usuarios
            .FirstOrDefaultAsync(u => u.Correo == correo);

        if (usuario is null)
        {
            usuario = new Usuario
            {
                Nombre = "Usuario de prueba",
                Correo = correo
            };

            context.Usuarios.Add(usuario);
        }

        usuario.PasswordHash =
            passwordService.HashPassword(password);

        await context.SaveChangesAsync();
    }
}

