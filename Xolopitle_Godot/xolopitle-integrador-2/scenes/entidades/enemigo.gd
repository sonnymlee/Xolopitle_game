extends CharacterBody2D
enum State {
	IDLE,
	CHASE,
	RETURN,
	ATTACK,
	DEAD
}

@export_category("Stats")
@export var speed:int = 40
@export var aggro_range: float = 50
@export var radio_territorio: float = 240.0
@export_category("Related Scene")
@export var death_scene: PackedScene
@export_category("Audio")
@export var distancia_max_sonido: float = 320.0
@export var volumen_min_db: float = -6.0
@export var volumen_max_db: float = 12.0

var state: State = State.IDLE

@onready var spawn_point: Vector2 = global_position
@onready var sprite: Sprite2D = $Sprite2D
@onready var animation_tree: AnimationTree = $AnimationTree
@onready var animation_playback: AnimationNodeStateMachinePlayback = $AnimationTree["parameters/playback"]
@onready var player: CharacterBody2D = get_tree().get_first_node_in_group("player")
@onready var nav_agent: NavigationAgent2D = $Navegacion
@onready var sfx_pasos: AudioStreamPlayer2D = $SfxPasos

func _ready() -> void:
	if not is_in_group("enemigos"):
		add_to_group("enemigos")
	animation_tree.set_active(true)
	sfx_pasos.finished.connect(_on_sfx_pasos_finished)
	
func _physics_process(_delta: float) -> void:
	var esta_moviendose := false
	var dist_jugador := distance_to_player()
	var jugador_en_territorio := player != null and player.global_position.distance_to(spawn_point) <= radio_territorio
	var enemigo_en_territorio := global_position.distance_to(spawn_point) <= radio_territorio

	if dist_jugador <= aggro_range and (jugador_en_territorio or enemigo_en_territorio):
		state = State.CHASE
		move()
		esta_moviendose = true
	elif global_position.distance_to(spawn_point) > 32:
		state = State.RETURN
		move()
		esta_moviendose = true
	elif state != State.IDLE:
		state = State.IDLE
		update_animation()

	actualizar_sonido_pasos(esta_moviendose)
		
func distance_to_player() -> float:
	if player == null:
		return INF
	return global_position.distance_to(player.global_position)

func move() -> void:
	if state == State.CHASE:
		nav_agent.target_position = player.global_position
	elif state == State.RETURN:
		nav_agent.target_position = spawn_point
	
	var next_path_position: Vector2 = nav_agent.get_next_path_position()
	velocity = global_position.direction_to(next_path_position) * speed
	
	if nav_agent.avoidance_enabled:
		nav_agent.set_velocity(velocity)
	else:
		_on_navigation_agent_2d_velocity_computed(velocity)
	move_and_slide()
	
	if state == State.IDLE or State.CHASE:
		if velocity.x < -0.01:
			sprite.flip_h = true
		elif velocity.x > 0.01:
			sprite.flip_h = false
	
	update_animation()
	

func update_animation() -> void:
	match  state:
		State.IDLE:
			animation_playback.travel('idle')
		State.CHASE:
			animation_playback.travel("moverx")
		State.RETURN:
			animation_playback.travel("moverab")
			

func _on_navigation_agent_2d_velocity_computed(safe_velocity: Vector2) -> void:
	nav_agent.velocity = safe_velocity


func _on_hitbox_body_entered(body: Node2D) -> void:
	if body == self or body is TileMapLayer:
		return
		
	if body.is_in_group("player"):
		set_physics_process(false)
		sfx_pasos.stop()
		if death_scene != null:
			# ¡ESTA ES LA LÍNEA CORREGIDA!
			get_tree().call_deferred("change_scene_to_packed", death_scene)
		else:
			print("ERROR: death_scene vacía en el Inspector.")

func actualizar_sonido_pasos(esta_moviendose: bool) -> void:
	var dist := distance_to_player()
	if not esta_moviendose or dist >= distancia_max_sonido:
		if sfx_pasos.playing:
			sfx_pasos.stop()
		return

	var cercania := clampf(1.0 - (dist / distancia_max_sonido), 0.0, 1.0)
	# Curva sqrt para que empiece a advertir claramente desde lejos y suba fuerte al acercarse
	sfx_pasos.volume_db = lerpf(volumen_min_db, volumen_max_db, sqrt(cercania))
	if not sfx_pasos.playing:
		sfx_pasos.play()

func _on_sfx_pasos_finished() -> void:
	if state == State.CHASE or state == State.RETURN:
		actualizar_sonido_pasos(true)
