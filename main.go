package main

import (
	"log"
	"net/http"
	"time"
)

// VisionTV Middleware: Proxy optimizado para streams HLS/DASH
// Diseñado para baja latencia y estabilidad en Android TV.

func main() {
	mux := http.NewServeMux()
	
	// Endpoint para health check del stream engine
	mux.HandleFunc("/health", func(w http.ResponseWriter, r *http.Request) {
		w.WriteHeader(http.StatusOK)
		w.Write([]byte("Vision-TV-Engine: OK"))
	})

	server := &http.Server{
		Addr:         ":8080",
		Handler:      mux,
		ReadTimeout:  5 * time.Second,
		WriteTimeout: 10 * time.Second,
	}

	log.Println("Vision-TV-Engine iniciado en :8080")
	if err := server.ListenAndServe(); err != nil {
		log.Fatalf("Error crítico en el motor: %v", err)
	}
}
