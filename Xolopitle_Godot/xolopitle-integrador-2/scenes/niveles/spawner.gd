extends Node2D

@export var enemigo_scene: PackedScene
@export var objetivo_scene: PackedScene
@export var radio_spawn: float = 400.0 # Qué tan lejos de ti aparecen las cosas
@export var max_enemigos: int = 5 # Límite para que no se llene de enemigos

@onready var player: Node2D = get_tree().get_first_node_in_group("player")
var timer_spawn: Timer

func _ready() -> void:
	# Creamos un temporizador por código
	timer_spawn = Timer.new()
	timer_spawn.wait_time = 4.0 # Empieza apareciendo algo cada 4 segundos
	timer_spawn.timeout.connect(_on_timer_spawn_timeout)
	add_child(timer_spawn)
	timer_spawn.start()

func _on_timer_spawn_timeout() -> void:
	# 1. Calcular la dificultad basada en el puntaje
	# Cada 500 puntos, el tiempo entre spawns baja 0.5 segundos (mínimo 1.5 seg)
	var nivel_dificultad = Global.puntaje_actual / 500.0
	timer_spawn.wait_time = max(1.5, 4.0 - (nivel_dificultad * 0.5))
	
	# 2. Decidir qué aparecer (50% enemigo, 50% objetivo)
	if randf() > 0.5:
		_spawnear_objeto(enemigo_scene, "enemigo")
	else:
		_spawnear_objeto(objetivo_scene, "objetivo")

func _spawnear_objeto(escena: PackedScene, tipo: String) -> void:
	if escena == null or player == null:
		return

	var enemigos_actuales := get_tree().get_nodes_in_group("enemigos")
	if tipo == "enemigo" and enemigos_actuales.size() >= max_enemigos:
		return

	var map := get_world_2d().navigation_map
	var punto_seguro := Vector2.ZERO
	var intentos := 6 if tipo == "enemigo" else 1

	for i in range(intentos):
		var angulo_aleatorio := randf() * TAU
		var direccion := Vector2(cos(angulo_aleatorio), sin(angulo_aleatorio))
		var posicion_spawn: Vector2 = player.global_position + (direccion * radio_spawn)
		punto_seguro = NavigationServer2D.map_get_closest_point(map, posicion_spawn)

		if tipo != "enemigo":
			break

		var muy_cerca_de_otro := false
		for enemigo in enemigos_actuales:
			if is_instance_valid(enemigo) and enemigo.global_position.distance_to(punto_seguro) < 200.0:
				muy_cerca_de_otro = true
				break
		if not muy_cerca_de_otro:
			break

	var instancia = escena.instantiate()
	var destino: Node = get_tree().current_scene
	if tipo == "enemigo" and destino.has_node("Personajes"):
		destino = destino.get_node("Personajes")
	elif tipo == "objetivo" and destino.has_node("Objetivos"):
		destino = destino.get_node("Objetivos")

	destino.add_child(instancia)
	instancia.global_position = punto_seguro

	if tipo == "enemigo":
		instancia.spawn_point = punto_seguro
		if not instancia.is_in_group("enemigos"):
			instancia.add_to_group("enemigos")
