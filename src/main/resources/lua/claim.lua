local key = KEYS[1]
local expireIn = tonumber(ARGV[1])
local id = ARGV[2]
local bodyHash = ARGV[3]

local exists = redis.call("EXISTS", key)

if exists == 1 then

    local setterHash = redis.call("HGET", key, "bodyhash");

    if bodyHash ~= setterHash then
        return "-2";
    end

    local state = redis.call("HGET", key , "state");

    if state == "COMPLETED" then
        local output = redis.call("HGET", key, "result");
        return "1\t" .. output
    end
    return "-1"
else
    redis.call("HSET", key, "state" , "IN_PROGRESS");
    redis.call("HSET", key, "owner", id);
    redis.call("HSET", key, "bodyhash", bodyHash);
    redis.call("EXPIRE", key , expireIn);
    return "0"
end
