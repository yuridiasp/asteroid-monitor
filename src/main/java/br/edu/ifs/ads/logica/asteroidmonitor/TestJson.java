package br.edu.ifs.ads.logica.asteroidmonitor;

import com.google.gson.Gson;

import br.edu.ifs.ads.logica.asteroidmonitor.model.NeoFeedResponse;

public class TestJson {
    
    // Substitua o método existente por este trecho (Java 15+).
    public static NeoFeedResponse RetornaJSONFicticio() {
        final String json = """
            {
            "element_count": 10,
            "near_earth_objects": {
                "2026-12-12": [
                {
                    "id": "123456",
                    "name": "Objeto de teste",
                    "absolute_magnitude_h": 22.0,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.1,
                        "estimated_diameter_max": 0.2
                    },
                    "meters": {
                        "estimated_diameter_min": 100.0,
                        "estimated_diameter_max": 200.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.062137119,
                        "estimated_diameter_max": 0.124274238
                    },
                    "feet": {
                        "estimated_diameter_min": 328.083989501,
                        "estimated_diameter_max": 656.167979003
                    }
                    },
                    "is_potentially_hazardous_asteroid": false,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-12",
                        "relative_velocity": {
                        "kilometers_per_second": "11.6666666667",
                        "kilometers_per_hour": "42000.0",
                        "miles_per_hour": "26097.590073968"
                        },
                        "miss_distance": {
                        "astronomical": "0.0233960549",
                        "lunar": "9.1050988554",
                        "kilometers": "3500000.0",
                        "miles": "2174799.1728306687"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                },
                {
                    "id": "123457",
                    "name": "Aurora",
                    "absolute_magnitude_h": 20.9,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.22,
                        "estimated_diameter_max": 0.44
                    },
                    "meters": {
                        "estimated_diameter_min": 220.0,
                        "estimated_diameter_max": 440.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.136701662,
                        "estimated_diameter_max": 0.273403325
                    },
                    "feet": {
                        "estimated_diameter_min": 721.784776903,
                        "estimated_diameter_max": 1443.569553806
                    }
                    },
                    "is_potentially_hazardous_asteroid": true,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-12",
                        "relative_velocity": {
                        "kilometers_per_second": "15.0",
                        "kilometers_per_hour": "54000.0",
                        "miles_per_hour": "33554.044380816"
                        },
                        "miss_distance": {
                        "astronomical": "0.0120322568",
                        "lunar": "4.6826222685",
                        "kilometers": "1800000.0",
                        "miles": "1118468.146027201"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                }
                ],
                "2026-12-13": [
                {
                    "id": "123458",
                    "name": "Boreal",
                    "absolute_magnitude_h": 25.5,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.02,
                        "estimated_diameter_max": 0.04
                    },
                    "meters": {
                        "estimated_diameter_min": 20.0,
                        "estimated_diameter_max": 40.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.012427424,
                        "estimated_diameter_max": 0.024854848
                    },
                    "feet": {
                        "estimated_diameter_min": 65.6167979,
                        "estimated_diameter_max": 131.233595801
                    }
                    },
                    "is_potentially_hazardous_asteroid": false,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-13",
                        "relative_velocity": {
                        "kilometers_per_second": "20.0",
                        "kilometers_per_hour": "72000.0",
                        "miles_per_hour": "44738.725841088"
                        },
                        "miss_distance": {
                        "astronomical": "0.0063503578",
                        "lunar": "2.471383975",
                        "kilometers": "950000.0",
                        "miles": "590302.6326254673"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                },
                {
                    "id": "123459",
                    "name": "Centelha",
                    "absolute_magnitude_h": 23.4,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.06,
                        "estimated_diameter_max": 0.12
                    },
                    "meters": {
                        "estimated_diameter_min": 60.0,
                        "estimated_diameter_max": 120.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.037282272,
                        "estimated_diameter_max": 0.074564543
                    },
                    "feet": {
                        "estimated_diameter_min": 196.850393701,
                        "estimated_diameter_max": 393.700787402
                    }
                    },
                    "is_potentially_hazardous_asteroid": false,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-13",
                        "relative_velocity": {
                        "kilometers_per_second": "8.3333333333",
                        "kilometers_per_hour": "30000.0",
                        "miles_per_hour": "18641.13576712"
                        },
                        "miss_distance": {
                        "astronomical": "0.0320860182",
                        "lunar": "12.4869927159",
                        "kilometers": "4800000.0",
                        "miles": "2982581.722739203"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                }
                ],
                "2026-12-14": [
                {
                    "id": "123460",
                    "name": "Duna",
                    "absolute_magnitude_h": 19.2,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.5,
                        "estimated_diameter_max": 0.9
                    },
                    "meters": {
                        "estimated_diameter_min": 500.0,
                        "estimated_diameter_max": 900.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.310685596,
                        "estimated_diameter_max": 0.559234073
                    },
                    "feet": {
                        "estimated_diameter_min": 1640.419947507,
                        "estimated_diameter_max": 2952.755905512
                    }
                    },
                    "is_potentially_hazardous_asteroid": true,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-14",
                        "relative_velocity": {
                        "kilometers_per_second": "10.0",
                        "kilometers_per_hour": "36000.0",
                        "miles_per_hour": "22369.362920544"
                        },
                        "miss_distance": {
                        "astronomical": "0.034759853",
                        "lunar": "13.5275754422",
                        "kilometers": "5200000.0",
                        "miles": "3231130.1996341366"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                },
                {
                    "id": "123461",
                    "name": "Estrela",
                    "absolute_magnitude_h": 22.8,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.08,
                        "estimated_diameter_max": 0.16
                    },
                    "meters": {
                        "estimated_diameter_min": 80.0,
                        "estimated_diameter_max": 160.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.049709695,
                        "estimated_diameter_max": 0.099419391
                    },
                    "feet": {
                        "estimated_diameter_min": 262.467191601,
                        "estimated_diameter_max": 524.934383202
                    }
                    },
                    "is_potentially_hazardous_asteroid": false,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-14",
                        "relative_velocity": {
                        "kilometers_per_second": "13.3333333333",
                        "kilometers_per_hour": "48000.0",
                        "miles_per_hour": "29825.817227392"
                        },
                        "miss_distance": {
                        "astronomical": "0.0173799265",
                        "lunar": "6.7637877211",
                        "kilometers": "2600000.0",
                        "miles": "1615565.0998170683"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                }
                ],
                "2026-12-15": [
                {
                    "id": "123462",
                    "name": "Farol",
                    "absolute_magnitude_h": 21.5,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.16,
                        "estimated_diameter_max": 0.32
                    },
                    "meters": {
                        "estimated_diameter_min": 160.0,
                        "estimated_diameter_max": 320.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.099419391,
                        "estimated_diameter_max": 0.198838782
                    },
                    "feet": {
                        "estimated_diameter_min": 524.934383202,
                        "estimated_diameter_max": 1049.868766404
                    }
                    },
                    "is_potentially_hazardous_asteroid": true,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-15",
                        "relative_velocity": {
                        "kilometers_per_second": "16.6666666667",
                        "kilometers_per_hour": "60000.0",
                        "miles_per_hour": "37282.27153424"
                        },
                        "miss_distance": {
                        "astronomical": "0.0073530458",
                        "lunar": "2.8616024974",
                        "kilometers": "1100000.0",
                        "miles": "683508.3114610673"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                },
                {
                    "id": "123463",
                    "name": "Horizonte",
                    "absolute_magnitude_h": 26.4,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.01,
                        "estimated_diameter_max": 0.03
                    },
                    "meters": {
                        "estimated_diameter_min": 10.0,
                        "estimated_diameter_max": 30.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.006213712,
                        "estimated_diameter_max": 0.018641136
                    },
                    "feet": {
                        "estimated_diameter_min": 32.80839895,
                        "estimated_diameter_max": 98.42519685
                    }
                    },
                    "is_potentially_hazardous_asteroid": false,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-15",
                        "relative_velocity": {
                        "kilometers_per_second": "6.6666666667",
                        "kilometers_per_hour": "24000.0",
                        "miles_per_hour": "14912.908613696"
                        },
                        "miss_distance": {
                        "astronomical": "0.0016043009",
                        "lunar": "0.6243496358",
                        "kilometers": "240000.0",
                        "miles": "149129.0861369601"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                }
                ],
                "2026-12-16": [
                {
                    "id": "123464",
                    "name": "Lume",
                    "absolute_magnitude_h": 21.9,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.14,
                        "estimated_diameter_max": 0.28
                    },
                    "meters": {
                        "estimated_diameter_min": 140.0,
                        "estimated_diameter_max": 280.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.086991967,
                        "estimated_diameter_max": 0.173983934
                    },
                    "feet": {
                        "estimated_diameter_min": 459.317585302,
                        "estimated_diameter_max": 918.635170604
                    }
                    },
                    "is_potentially_hazardous_asteroid": true,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-16",
                        "relative_velocity": {
                        "kilometers_per_second": "11.6666666667",
                        "kilometers_per_hour": "42000.0",
                        "miles_per_hour": "26097.590073968"
                        },
                        "miss_distance": {
                        "astronomical": "0.0213906788",
                        "lunar": "8.3246618106",
                        "kilometers": "3200000.0",
                        "miles": "1988387.8151594687"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                },
                {
                    "id": "123465",
                    "name": "Miragem",
                    "absolute_magnitude_h": 24.2,
                    "estimated_diameter": {
                    "kilometers": {
                        "estimated_diameter_min": 0.04,
                        "estimated_diameter_max": 0.08
                    },
                    "meters": {
                        "estimated_diameter_min": 40.0,
                        "estimated_diameter_max": 80.0
                    },
                    "miles": {
                        "estimated_diameter_min": 0.024854848,
                        "estimated_diameter_max": 0.049709695
                    },
                    "feet": {
                        "estimated_diameter_min": 131.233595801,
                        "estimated_diameter_max": 262.467191601
                    }
                    },
                    "is_potentially_hazardous_asteroid": false,
                    "close_approach_data": [
                    {
                        "close_approach_date": "2026-12-16",
                        "relative_velocity": {
                        "kilometers_per_second": "14.1666666667",
                        "kilometers_per_hour": "51000.0",
                        "miles_per_hour": "31689.930804104"
                        },
                        "miss_distance": {
                        "astronomical": "0.0274068072",
                        "lunar": "10.6659729448",
                        "kilometers": "4100000.0",
                        "miles": "2547621.888173069"
                        },
                        "orbiting_body": "Earth"
                    }
                    ]
                }
                ]
            }
            }
            """;
        return new Gson().fromJson(json, NeoFeedResponse.class);
    }
}
