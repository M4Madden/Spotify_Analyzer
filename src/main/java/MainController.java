import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import java.util.List;
import se.michaelthelin.spotify.SpotifyApi;

public class MainController {
    @FXML private Label acc_name;
    @FXML private Label playlist_title;
    @FXML private Label song_title;
    @FXML private ListView<PlaylistItem> playlist_list;
    @FXML private ListView<TrackItem> song_list;
    @FXML private ListView<String> data_list;
    @FXML private MenuItem linkSpotify;

    private SpotifyDataService dataService;

    @FXML
    private void initialize() {
        acc_name.setText("Not linked");
        playlist_title.setText("Select a playlist");
        song_title.setText("Song details");

        // When user clicks a playlist, load its tracks into song_list
        playlist_list.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel == null || dataService == null) return;

            playlist_title.setText("Loading " + sel.name() + "...");
            song_list.getItems().clear();
            data_list.getItems().clear();

            new Thread(() -> {
                List<TrackItem> tracks = dataService.getPlaylistTracks(sel.id());
                Platform.runLater(() -> {
                    playlist_title.setText(sel.name() + " (" + tracks.size() + " songs)");
                    song_list.getItems().setAll(tracks);
                });
            }).start();
        });

        // When user clicks a song, show its details in data_list
        song_list.getSelectionModel().selectedItemProperty().addListener((obs, old, track) -> {
            if (track == null) return;

            song_title.setText(track.name());
            int totalSec = track.durationMs() / 1000;
            String duration = String.format("%d:%02d", totalSec / 60, totalSec % 60);

            data_list.getItems().setAll(
                    "Title: " + track.name(),
                    "Artist: " + track.artists(),
                    "Album: " + track.album(),
                    "Release Date: " + track.releaseDate(),
                    "Duration: " + duration
            );
        });
    }

    @FXML
    private void onLinkSpotify() {
        linkSpotify.setDisable(true);
        acc_name.setText("Opening browser...");

        new Thread(() -> {
            try {
                SpotifyApi api = spotify_auth.link();
                dataService = new SpotifyDataService(api);

                String userName = dataService.getUserDisplayName();
                List<PlaylistItem> playlists = dataService.getUserPlaylists();

                Platform.runLater(() -> {
                    acc_name.setText(userName);
                    playlist_list.getItems().setAll(playlists);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    acc_name.setText("Error: " + ex.getMessage());
                    linkSpotify.setDisable(false);
                });
            }
        }).start();
    }

    @FXML
    private void onClose() {
        Platform.exit();
    }
}