package br.prandini.cosmomatrix.service;

import br.prandini.cosmomatrix.model.Launch;

import java.io.IOException;
import java.util.List;

public class SpacexService {

    private static final String BASE_URL = "https://api.spacexdata.com/v4";

    private static final String UPCOMING_LAUNCHES_URL = BASE_URL + "/launches/upcoming";

    public List<Launch> getUpcomingLaunches() throws IOException {
        return HttpClientUtil.getList(UPCOMING_LAUNCHES_URL, Launch.class);
    }
}

