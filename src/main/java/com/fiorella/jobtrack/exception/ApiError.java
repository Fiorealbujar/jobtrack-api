package com.fiorella.jobtrack.exception;

import java.util.Map;

public record ApiError(int estado, String mensaje, Map<String, String> errores) {
}