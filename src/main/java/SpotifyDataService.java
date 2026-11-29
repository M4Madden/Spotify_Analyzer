import java.util.ArrayList;
import java.util.List;

import se.michaelthelin.spotify.SpotifyApi;
import se.michaelthelin.spotify.model_objects.IPlaylistItem;
import se.michaelthelin.spotify.model_objects.specification.ArtistSimplified;
import se.michaelthelin.spotify.model_objects.specification.Paging;
import se.michaelthelin.spotify.model_objects.specification.PlaylistSimplified;
import se.michaelthelin.spotify.model_objects.specification.PlaylistTrack;
import se.michaelthelin.spotify.model_objects.specification.Track;
import se.michaelthelin.spotify.model_objects.specification.User;

public class SpotifyDataService {

    private final SpotifyApi spotifyApi;

    public SpotifyDataService(SpotifyApi spotifyApi) {
        this.spotifyApi = spotifyApi;
    }

    public String getUserDisplayName() {
        try {
            User user = spotifyApi.getCurrentUsersProfile().build().execute();
            return user.getDisplayName();
        } catch (Exception e) {
            System.err.println("Failed to fetch user profile: " + e.getMessage());
            return "Unknown User";
        }
    }

    public List<PlaylistItem> getUserPlaylists() {
        List<PlaylistItem> playlists = new ArrayList<>();
        try {
            Paging<PlaylistSimplified> playlistPaging = spotifyApi
                    .getListOfCurrentUsersPlaylists()
                    .limit(20)
                    .build()
                    .execute();

            for (PlaylistSimplified playlist : playlistPaging.getItems()) {
                playlists.add(new PlaylistItem(playlist.getId(), playlist.getName()));
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch playlists: " + e.getMessage());
        }
        return playlists;
    }

    public List<TrackItem> getPlaylistTracks(String playlistId) {
        List<TrackItem> tracks = new ArrayList<>();
        try {
            Paging<PlaylistTrack> trackPaging = spotifyApi
                    .getPlaylistsItems(playlistId)
                    .limit(50)
                    .build()
                    .execute();

            for (PlaylistTrack item : trackPaging.getItems()) {
                IPlaylistItem raw = item.getTrack();
                if (raw instanceof Track track) {
                    String artistNames = formatArtists(track.getArtists());
                    String albumName = track.getAlbum() != null ? track.getAlbum().getName() : "Unknown Album";
                    String releaseDate = track.getAlbum() != null ? track.getAlbum().getReleaseDate() : "Unknown";
                    tracks.add(new TrackItem(
                            track.getId(),
                            track.getName(),
                            artistNames,
                            albumName,
                            track.getDurationMs(),
                            releaseDate
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch playlist tracks: " + e.getMessage());
        }
        return tracks;
    }

    private String formatArtists(ArtistSimplified[] artists) {
        if (artists == null || artists.length == 0) return "Unknown Artist";
        List<String> names = new ArrayList<>();
        for (ArtistSimplified a : artists) {
            names.add(a.getName());
        }
        return String.join(", ", names);
    }
}