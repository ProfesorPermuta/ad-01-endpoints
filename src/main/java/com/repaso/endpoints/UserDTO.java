package com.repaso.endpoints;

/** Datos que envía el cliente en POST y PUT (sin id: lo gestiona el servidor). */
public record UserDTO(String name, String email) {}
