package com.ute.techdash.ui.media

// 📁 Nuevo archivo → ui/media/ReproductorAudio.kt
data class PistaAudio(
    val id:        Int,
    val titulo:    String,
    val artista:   String,
    val urlAudio:  String,
    val urlPortada: String? = null,
    val duracion:  Long     = 0L
)

@Composable
fun ReproductorAudio(
    playlist: List<PistaAudio>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Reproductor con toda la playlist cargada
    val reproductor = remember {
        ExoPlayer.Builder(context).build().apply {
            val items = playlist.map { pista ->
                MediaItem.Builder()
                    .setUri(pista.urlAudio)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(pista.titulo)
                            .setArtist(pista.artista)
                            .setArtworkUri(
                                pista.urlPortada?.let { android.net.Uri.parse(it) }
                            )
                            .build()
                    )
                    .build()
            }
            setMediaItems(items)
            prepare()
        }
    }

    DisposableEffect(Unit) {
        onDispose { reproductor.release() }
    }

    // Estado reactivo
    var indiceActual     by remember { mutableIntStateOf(0) }
    var reproduciendo    by remember { mutableStateOf(false) }
    var progreso         by remember { mutableFloatStateOf(0f) }
    var duracion         by remember { mutableLongStateOf(0L) }
    var modoRepeticion   by remember { mutableStateOf(Player.REPEAT_MODE_OFF) }
    var mezclado         by remember { mutableStateOf(false) }

    LaunchedEffect(reproductor) {
        while (true) {
            reproduciendo  = reproductor.isPlaying
            progreso       = if (reproductor.duration > 0)
                reproductor.currentPosition.toFloat() / reproductor.duration else 0f
            duracion       = reproductor.duration.coerceAtLeast(0)
            indiceActual   = reproductor.currentMediaItemIndex
            kotlinx.coroutines.delay(500)
        }
    }

    val pistaActual = playlist.getOrNull(indiceActual)

    Column(modifier = modifier.fillMaxWidth().padding(16.dp)) {

        // Portada
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (pistaActual?.urlPortada != null) {
                AsyncImage(
                    model              = pistaActual.urlPortada,
                    contentDescription = "Portada",
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    Icons.Default.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint     = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Título y artista
        Text(
            pistaActual?.titulo  ?: "Sin título",
            style      = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines   = 1,
            overflow   = TextOverflow.Ellipsis
        )
        Text(
            pistaActual?.artista ?: "Artista desconocido",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        // Barra de progreso
        Slider(
            value         = progreso,
            onValueChange = { reproductor.seekTo((it * duracion).toLong()) },
            modifier      = Modifier.fillMaxWidth()
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatearTiempo(reproductor.currentPosition),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(formatearTiempo(duracion),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(8.dp))

        // Controles de reproducción
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            // Mezclar
            IconButton(onClick = {
                mezclado = !mezclado
                reproductor.shuffleModeEnabled = mezclado
            }) {
                Icon(
                    Icons.Default.Shuffle,
                    null,
                    tint = if (mezclado) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Anterior
            IconButton(
                onClick  = { reproductor.seekToPreviousMediaItem() },
                enabled  = reproductor.hasPreviousMediaItem()
            ) {
                Icon(Icons.Default.SkipPrevious, null, modifier = Modifier.size(36.dp))
            }

            // Play / Pause
            FilledIconButton(
                onClick  = {
                    if (reproductor.isPlaying) reproductor.pause()
                    else reproductor.play()
                },
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    if (reproduciendo) Icons.Default.Pause else Icons.Default.PlayArrow,
                    null,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Siguiente
            IconButton(
                onClick  = { reproductor.seekToNextMediaItem() },
                enabled  = reproductor.hasNextMediaItem()
            ) {
                Icon(Icons.Default.SkipNext, null, modifier = Modifier.size(36.dp))
            }

            // Repetir
            IconButton(onClick = {
                modoRepeticion = when (modoRepeticion) {
                    Player.REPEAT_MODE_OFF  -> Player.REPEAT_MODE_ONE
                    Player.REPEAT_MODE_ONE  -> Player.REPEAT_MODE_ALL
                    else                   -> Player.REPEAT_MODE_OFF
                }
                reproductor.repeatMode = modoRepeticion
            }) {
                Icon(
                    when (modoRepeticion) {
                        Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                        Player.REPEAT_MODE_ALL -> Icons.Default.Repeat
                        else                   -> Icons.Default.Repeat
                    },
                    null,
                    tint = if (modoRepeticion != Player.REPEAT_MODE_OFF)
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Lista de pistas
        Text("Lista de reproducción",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        playlist.forEachIndexed { index, pista ->
            val esActual = index == indiceActual
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (esActual) MaterialTheme.colorScheme.primaryContainer
                        else Color.Transparent
                    )
                    .clickable { reproductor.seekToMediaItem(index) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (esActual && reproduciendo) {
                    Icon(Icons.Default.Equalizer, null,
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp))
                } else {
                    Text(
                        "${index + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(20.dp)
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(pista.titulo,
                        fontWeight = if (esActual) FontWeight.Bold else FontWeight.Normal,
                        maxLines   = 1, overflow = TextOverflow.Ellipsis,
                        color      = if (esActual) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface)
                    Text(pista.artista,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}