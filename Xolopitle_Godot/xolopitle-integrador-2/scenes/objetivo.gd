
extends Area2D

@export var nombre: String = "Cadena de suministros"
@export var dificultad: String = "Alta"
@export var valor: int = 500
@export var tiempo_hackeo: float = 4.0 # Segundos que durará el hackeo

var completado: bool = false
var jugador_cerca: bool = false
var esta_hackeando: bool = false
var puntos_hackeo: int = 0

# Comandos falsos para dar ambiente de "hacking"
var comandos_falsos = [
	"sudo apt-get install hack_tools",
	"Bypassing firewall...",
	"Decrypting AES-256 keys...",
	"Injecting payload...",
	"Accessing mainframe...",
	"Extracting sensitive data..."
]

@onready var info: Label = $Info
@onready var timer: Timer = $Timer

func _ready() -> void:
	info.visible = false
	# Hacemos que el texto se ajuste si es muy largo
	info.autowrap_mode = TextServer.AUTOWRAP_WORD_SMART 
	
	body_entered.connect(_on_body_entered)
	body_exited.connect(_on_body_exited)
	timer.timeout.connect(_on_timer_timeout)
	timer.one_shot = true

func _on_body_entered(body: Node2D) -> void:
	if body is CharacterBody2D and not completado:
		jugador_cerca = true
		info.text = "Presiona ENTER para hackear"
		info.visible = true

func _on_body_exited(body: Node2D) -> void:
	if body is CharacterBody2D:
		jugador_cerca = false
		info.visible = false
		
		# Si el jugador se va a la mitad del hackeo, se cancela
		if esta_hackeando:
			cancelar_hackeo()

func _input(event: InputEvent) -> void:
	# Si no estamos cerca o ya se completó, ignoramos el input
	if not jugador_cerca or completado:
		return

	# 1. Iniciar hackeo con ENTER o Espacio
	if event.is_action_pressed("ui_accept") and not esta_hackeando:
		iniciar_hackeo()

	# 2. Presionar ESPACIO para sumar puntos
	elif esta_hackeando and event is InputEventKey and event.keycode == KEY_SPACE and event.pressed and not event.is_echo():
		puntos_hackeo += 10
		actualizar_texto_hackeo()

	# 1. Iniciar el hackeo con ENTER
	if event.is_action_pressed("ui_accept") and not esta_hackeando:
		iniciar_hackeo()

	# 2. Presionar ESPACIO repetidamente para sumar puntos
	elif esta_hackeando and event is InputEventKey and event.keycode == KEY_SPACE and event.pressed and not event.is_echo():
		puntos_hackeo += 10 # Cuántos puntos da cada tecla
		actualizar_texto_hackeo()

func iniciar_hackeo() -> void:
	esta_hackeando = true
	puntos_hackeo = 0
	info.text = "Iniciando hackeo...\nPresiona ESPACIO rápidamente!"
	timer.start(tiempo_hackeo)

func actualizar_texto_hackeo() -> void:
	# Elegimos un comando aleatorio para mostrar
	var comando_aleatorio = comandos_falsos.pick_random()
	info.text = "[HACKEANDO...] %s\n\nPresiona ESPACIO: %d pts" % [comando_aleatorio, puntos_hackeo]

func cancelar_hackeo() -> void:
	esta_hackeando = false
	timer.stop()
	puntos_hackeo = 0
	info.text = "Hackeo cancelado.\nPresiona ENTER para reintentar"

func _on_timer_timeout() -> void:
	# El tiempo terminó, se completa el objetivo
	esta_hackeando = false
	completado = true
	
	var puntos_totales = valor + puntos_hackeo
	Global.puntaje_actual += puntos_totales
	print("¡Hackeo completado! Ganaste: ", puntos_totales, " puntos.")
	
	# ¡AQUÍ ESTÁ LA MAGIA! Destruye el nodo completo
	queue_free()
