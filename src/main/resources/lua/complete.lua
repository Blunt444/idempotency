local key = KEYS[1]
local result = ARGV[1]
local expireIn = ARGV[2]

local exists = redis.call("EXISTS", key);

if exists == 0 then
    return 0
end

redis.call("HSET", key , "state", "COMPLETED");
redis.call("HSET", key , "result", result);
redis.call("EXPIRE", key, expireIn);

return 1